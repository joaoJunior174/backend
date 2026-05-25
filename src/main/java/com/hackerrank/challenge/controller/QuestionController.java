package com.hackerrank.challenge.controller;

import com.hackerrank.challenge.rest.api.QuestionsApi;
import com.hackerrank.challenge.model.AnswerCreateRequest;
import com.hackerrank.challenge.model.AnswerResponse;
import com.hackerrank.challenge.model.BuyerMessageCreateRequest;
import com.hackerrank.challenge.model.BuyerMessageResponse;
import com.hackerrank.challenge.model.ProblemType;
import com.hackerrank.challenge.model.QuestionCreateRequest;
import com.hackerrank.challenge.model.QuestionPageResponse;
import com.hackerrank.challenge.model.QuestionResponse;
import com.hackerrank.challenge.model.ResolveOrderQuestionsResponse;
import com.hackerrank.challenge.model.QuestionStatus;
import com.hackerrank.challenge.security.SecurityUtils;
import com.hackerrank.challenge.service.QuestionService;
import com.hackerrank.challenge.util.PageableUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("${base.path}")
public class QuestionController implements QuestionsApi {

    private final QuestionService questionService;

    @Override
    public ResponseEntity<QuestionPageResponse> listQuestionsByOrder(
            Long orderId,
            Integer page,
            Integer size,
            List<String> sort,
            QuestionStatus status,
            ProblemType problemType) {
        return ResponseEntity.ok(questionService.listByOrder(
                SecurityUtils.currentSellerId(),
                orderId,
                status,
                problemType,
                PageableUtils.of(page, size, sort)));
    }

    @Override
    public ResponseEntity<QuestionResponse> createQuestion(Long orderId, QuestionCreateRequest questionCreateRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(questionService.create(SecurityUtils.currentSellerId(), orderId, questionCreateRequest));
    }

    @Override
    public ResponseEntity<QuestionPageResponse> listOpenQuestionsByPriority(Integer page, Integer size) {
        return ResponseEntity.ok(questionService.listOpenByPriority(
                SecurityUtils.currentSellerId(),
                PageableUtils.of(page, size, List.of())));
    }

    @Override
    public ResponseEntity<BuyerMessageResponse> addBuyerMessage(
            Long questionId, BuyerMessageCreateRequest buyerMessageCreateRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(questionService.addBuyerMessage(
                        SecurityUtils.currentSellerId(), questionId, buyerMessageCreateRequest));
    }

    @Override
    public ResponseEntity<AnswerResponse> answerQuestion(Long questionId, AnswerCreateRequest answerCreateRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(questionService.answer(SecurityUtils.currentSellerId(), questionId, answerCreateRequest));
    }

    @Override
    public ResponseEntity<ResolveOrderQuestionsResponse> resolveOrderQuestions(Long orderId) {
        return ResponseEntity.ok(
                questionService.resolveOrderQuestions(SecurityUtils.currentSellerId(), orderId));
    }
}
