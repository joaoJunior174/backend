package com.hackerrank.challenge.service;

import com.hackerrank.challenge.exception.ApiException;
import com.hackerrank.challenge.exception.ResourceNotFoundException;
import com.hackerrank.challenge.mapper.DomainEnumConverter;
import com.hackerrank.challenge.mapper.QuestionMapper;
import com.hackerrank.challenge.model.BuyerMessage;
import com.hackerrank.challenge.model.BuyerQuestion;
import com.hackerrank.challenge.model.SellerAnswer;
import com.hackerrank.challenge.model.enums.QuestionStatus;
import com.hackerrank.challenge.repository.BuyerMessageRepository;
import com.hackerrank.challenge.repository.BuyerQuestionRepository;
import com.hackerrank.challenge.repository.SellerAnswerRepository;
import com.hackerrank.challenge.model.AnswerCreateRequest;
import com.hackerrank.challenge.model.AnswerResponse;
import com.hackerrank.challenge.model.BuyerMessageCreateRequest;
import com.hackerrank.challenge.model.BuyerMessageResponse;
import com.hackerrank.challenge.model.QuestionCreateRequest;
import com.hackerrank.challenge.model.QuestionPageResponse;
import com.hackerrank.challenge.model.QuestionResponse;
import com.hackerrank.challenge.model.ResolveOrderQuestionsResponse;
import com.hackerrank.challenge.specification.QuestionSpecification;
import com.hackerrank.challenge.util.PageResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionService {

    private final BuyerQuestionRepository buyerQuestionRepository;
    private final SellerAnswerRepository sellerAnswerRepository;
    private final BuyerMessageRepository buyerMessageRepository;
    private final OrderService orderService;
    private final QuestionMapper questionMapper;
    private final DomainEnumConverter enumConverter;

    @Transactional
    public QuestionResponse create(Long sellerId, Long orderId, QuestionCreateRequest request) {
        orderService.findOwned(sellerId, orderId);
        BuyerQuestion question = new BuyerQuestion();
        question.setOrderId(orderId);
        question.setProductId(request.getProductId());
        question.setBuyerId(request.getBuyerId());
        question.setText(request.getText());
        question.setProblemType(enumConverter.toDomain(request.getProblemType()));
        question.setStatus(QuestionStatus.OPEN);
        question.setCreatedAt(LocalDateTime.now());
        BuyerQuestion saved = buyerQuestionRepository.save(question);
        log.info("Question created: id={}, orderId={}, sellerId={}", saved.getId(), orderId, sellerId);
        return questionMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public QuestionPageResponse listByOrder(
            Long sellerId,
            Long orderId,
            com.hackerrank.challenge.model.QuestionStatus status,
            com.hackerrank.challenge.model.ProblemType problemType,
            Pageable pageable) {
        orderService.findOwned(sellerId, orderId);
        Page<BuyerQuestion> page = buyerQuestionRepository.findAll(
                QuestionSpecification.withFilter(
                        orderId,
                        status == null ? null : enumConverter.toDomain(status),
                        problemType == null ? null : enumConverter.toDomain(problemType)),
                pageable);
        page.getContent().forEach(this::loadConversation);
        return PageResponses.map(page, questionMapper::toResponse, pageSetter());
    }

    @Transactional(readOnly = true)
    public QuestionPageResponse listOpenByPriority(Long sellerId, Pageable pageable) {
        Page<BuyerQuestion> page = buyerQuestionRepository.findOpenBySellerOrderedByPriority(
                sellerId, QuestionStatus.OPEN, pageable);
        page.getContent().forEach(this::loadConversation);
        return PageResponses.map(page, questionMapper::toResponse, pageSetter());
    }

    @Transactional
    public AnswerResponse answer(Long sellerId, Long questionId, AnswerCreateRequest request) {
        BuyerQuestion question = buyerQuestionRepository.findByIdAndSellerId(questionId, sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

        if (question.getStatus() == QuestionStatus.RESOLVED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Question already resolved");
        }

        SellerAnswer answer = new SellerAnswer();
        answer.setQuestion(question);
        answer.setSellerId(sellerId);
        answer.setText(request.getText());
        answer.setCreatedAt(LocalDateTime.now());
        sellerAnswerRepository.save(answer);

        if (question.getAnsweredAt() == null) {
            question.setAnsweredAt(LocalDateTime.now());
            buyerQuestionRepository.save(question);
        }

        question.getAnswers().add(answer);
        log.info("Question answered: questionId={}, sellerId={}", questionId, sellerId);
        return questionMapper.toAnswer(answer);
    }

    @Transactional
    public BuyerMessageResponse addBuyerMessage(
            Long sellerId, Long questionId, BuyerMessageCreateRequest request) {
        BuyerQuestion question = buyerQuestionRepository.findByIdAndSellerId(questionId, sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

        if (question.getStatus() == QuestionStatus.RESOLVED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Question already resolved");
        }

        BuyerMessage message = new BuyerMessage();
        message.setQuestion(question);
        message.setBuyerId(question.getBuyerId());
        message.setText(request.getText());
        message.setCreatedAt(LocalDateTime.now());
        buyerMessageRepository.save(message);

        question.getBuyerMessages().add(message);
        return questionMapper.toBuyerMessage(message);
    }

    @Transactional
    public ResolveOrderQuestionsResponse resolveOrderQuestions(Long sellerId, Long orderId) {
        orderService.findOwned(sellerId, orderId);
        List<BuyerQuestion> openQuestions =
                buyerQuestionRepository.findByOrderIdAndStatus(orderId, QuestionStatus.OPEN);

        LocalDateTime now = LocalDateTime.now();
        for (BuyerQuestion question : openQuestions) {
            question.setStatus(QuestionStatus.RESOLVED);
            question.setResolvedAt(now);
            buyerQuestionRepository.save(question);
        }

        ResolveOrderQuestionsResponse response = new ResolveOrderQuestionsResponse();
        response.setOrderId(orderId);
        response.setResolvedCount(openQuestions.size());
        log.info("Order questions resolved: orderId={}, count={}, sellerId={}",
                orderId, openQuestions.size(), sellerId);
        return response;
    }

    private void loadConversation(BuyerQuestion question) {
        question.getAnswers().size();
        question.getBuyerMessages().size();
    }

    private PageResponses.PageSetter<QuestionResponse, QuestionPageResponse> pageSetter() {
        return new PageResponses.PageSetter<>() {
            @Override
            public QuestionPageResponse create() {
                return new QuestionPageResponse();
            }

            @Override
            public void setContent(QuestionPageResponse target, java.util.List<QuestionResponse> content) {
                target.setContent(content);
            }

            @Override
            public void setPage(QuestionPageResponse target, int page) {
                target.setPage(page);
            }

            @Override
            public void setSize(QuestionPageResponse target, int size) {
                target.setSize(size);
            }

            @Override
            public void setTotalElements(QuestionPageResponse target, long totalElements) {
                target.setTotalElements(totalElements);
            }

            @Override
            public void setTotalPages(QuestionPageResponse target, int totalPages) {
                target.setTotalPages(totalPages);
            }
        };
    }
}
