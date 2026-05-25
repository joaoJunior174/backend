package com.sellerdashboard.service;

import com.sellerdashboard.exception.ApiException;
import com.sellerdashboard.mapper.DomainEnumConverter;
import com.sellerdashboard.mapper.QuestionMapper;
import com.sellerdashboard.model.BuyerMessage;
import com.sellerdashboard.model.BuyerQuestion;
import com.sellerdashboard.model.SalesOrder;
import com.sellerdashboard.model.SellerAnswer;
import com.sellerdashboard.model.enums.OrderState;
import com.sellerdashboard.model.enums.OrderStatus;
import com.sellerdashboard.model.enums.ProblemType;
import com.sellerdashboard.model.enums.QuestionStatus;
import com.sellerdashboard.repository.BuyerMessageRepository;
import com.sellerdashboard.repository.BuyerQuestionRepository;
import com.sellerdashboard.repository.SellerAnswerRepository;
import com.sellerdashboard.model.AnswerCreateRequest;
import com.sellerdashboard.model.BuyerMessageCreateRequest;
import com.sellerdashboard.model.QuestionCreateRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionServiceTest {

    @Mock
    private BuyerQuestionRepository buyerQuestionRepository;
    @Mock
    private SellerAnswerRepository sellerAnswerRepository;
    @Mock
    private BuyerMessageRepository buyerMessageRepository;
    @Mock
    private OrderService orderService;
    @Mock
    private DomainEnumConverter enumConverter;
    @Mock
    private QuestionMapper questionMapper;
    @InjectMocks
    private QuestionService questionService;

    @Test
    void createQuestionStartsAsOpen() {
        Long sellerId = 1001L;
        Long orderId = 1L;
        when(orderService.findOwned(sellerId, orderId)).thenReturn(sampleOrder(sellerId, orderId));
        when(enumConverter.toDomain(com.sellerdashboard.model.ProblemType.PAYMENT_ISSUE))
                .thenReturn(ProblemType.PAYMENT_ISSUE);
        when(buyerQuestionRepository.save(any())).thenAnswer(inv -> {
            BuyerQuestion q = inv.getArgument(0);
            q.setId(10L);
            return q;
        });
        com.sellerdashboard.model.QuestionResponse mapped = new com.sellerdashboard.model.QuestionResponse();
        mapped.setStatus(com.sellerdashboard.model.QuestionStatus.OPEN);
        mapped.setPriority(1);
        when(questionMapper.toResponse(any())).thenReturn(mapped);

        QuestionCreateRequest request = new QuestionCreateRequest();
        request.setBuyerId("buyer-1");
        request.setText("Problema no pagamento");
        request.setProblemType(com.sellerdashboard.model.ProblemType.PAYMENT_ISSUE);

        var response = questionService.create(sellerId, orderId, request);

        assertThat(response.getStatus()).isEqualTo(com.sellerdashboard.model.QuestionStatus.OPEN);
        assertThat(response.getPriority()).isEqualTo(1);
    }

    @Test
    void answerResolvedQuestionThrows() {
        BuyerQuestion question = new BuyerQuestion();
        question.setId(5L);
        question.setStatus(QuestionStatus.RESOLVED);
        when(buyerQuestionRepository.findByIdAndSellerId(5L, 1001L)).thenReturn(Optional.of(question));

        AnswerCreateRequest request = new AnswerCreateRequest();
        request.setText("Resposta");

        assertThatThrownBy(() -> questionService.answer(1001L, 5L, request))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void answerKeepsQuestionOpen() {
        BuyerQuestion question = new BuyerQuestion();
        question.setId(5L);
        question.setStatus(QuestionStatus.OPEN);
        when(buyerQuestionRepository.findByIdAndSellerId(5L, 1001L)).thenReturn(Optional.of(question));
        when(sellerAnswerRepository.save(any())).thenAnswer(inv -> {
            SellerAnswer a = inv.getArgument(0);
            a.setId(99L);
            return a;
        });
        when(questionMapper.toAnswer(any())).thenReturn(new com.sellerdashboard.model.AnswerResponse());

        AnswerCreateRequest answerRequest = new AnswerCreateRequest();
        answerRequest.setText("Primeira resposta");
        questionService.answer(1001L, 5L, answerRequest);

        assertThat(question.getStatus()).isEqualTo(QuestionStatus.OPEN);
        verify(sellerAnswerRepository).save(any());
        verify(buyerQuestionRepository).save(question);
    }

    @Test
    void addBuyerMessageKeepsQuestionOpen() {
        BuyerQuestion question = new BuyerQuestion();
        question.setId(7L);
        question.setBuyerId("buyer-1");
        question.setStatus(QuestionStatus.OPEN);
        when(buyerQuestionRepository.findByIdAndSellerId(7L, 1001L)).thenReturn(Optional.of(question));
        when(buyerMessageRepository.save(any())).thenAnswer(inv -> {
            BuyerMessage m = inv.getArgument(0);
            m.setId(50L);
            return m;
        });
        when(questionMapper.toBuyerMessage(any())).thenReturn(new com.sellerdashboard.model.BuyerMessageResponse());

        BuyerMessageCreateRequest request = new BuyerMessageCreateRequest();
        request.setText("Nova mensagem");
        questionService.addBuyerMessage(1001L, 7L, request);

        assertThat(question.getStatus()).isEqualTo(QuestionStatus.OPEN);
        verify(buyerMessageRepository).save(any());
    }

    @Test
    void resolveOrderMarksOpenQuestions() {
        Long sellerId = 1001L;
        Long orderId = 1L;
        BuyerQuestion q1 = new BuyerQuestion();
        q1.setId(1L);
        q1.setStatus(QuestionStatus.OPEN);
        BuyerQuestion q2 = new BuyerQuestion();
        q2.setId(2L);
        q2.setStatus(QuestionStatus.OPEN);
        when(orderService.findOwned(sellerId, orderId)).thenReturn(sampleOrder(sellerId, orderId));
        when(buyerQuestionRepository.findByOrderIdAndStatus(orderId, QuestionStatus.OPEN))
                .thenReturn(java.util.List.of(q1, q2));

        var response = questionService.resolveOrderQuestions(sellerId, orderId);

        assertThat(response.getResolvedCount()).isEqualTo(2);
        assertThat(q1.getStatus()).isEqualTo(QuestionStatus.RESOLVED);
        assertThat(q2.getStatus()).isEqualTo(QuestionStatus.RESOLVED);
        assertThat(q1.getResolvedAt()).isNotNull();
    }

    private static SalesOrder sampleOrder(Long sellerId, Long orderId) {
        SalesOrder order = new SalesOrder();
        order.setEntityId(orderId);
        order.setSellerId(sellerId);
        order.setIncrementId("100");
        order.setCustomerEmail("a@b.com");
        order.setCustomerFirstname("A");
        order.setState(OrderState.NEW);
        order.setStatus(OrderStatus.PENDING);
        order.setGrandTotal(BigDecimal.TEN);
        return order;
    }
}
