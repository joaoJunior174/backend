package com.hackerrank.challenge.mapper;

import com.hackerrank.challenge.model.BuyerMessage;
import com.hackerrank.challenge.model.BuyerQuestion;
import com.hackerrank.challenge.model.SellerAnswer;
import com.hackerrank.challenge.model.AnswerResponse;
import com.hackerrank.challenge.model.BuyerMessageResponse;
import com.hackerrank.challenge.model.QuestionResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", uses = DomainEnumConverter.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface QuestionMapper {

    @Mapping(target = "priority", expression = "java(question.getProblemType().getPriority())")
    @Mapping(target = "buyerMessages", source = "buyerMessages")
    @Mapping(target = "answers", source = "answers")
    QuestionResponse toResponse(BuyerQuestion question);

    @Mapping(target = "questionId", source = "question.id")
    AnswerResponse toAnswer(SellerAnswer answer);

    @Mapping(target = "questionId", source = "question.id")
    BuyerMessageResponse toBuyerMessage(BuyerMessage message);
}
