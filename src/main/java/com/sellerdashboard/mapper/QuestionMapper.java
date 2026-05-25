package com.sellerdashboard.mapper;

import com.sellerdashboard.model.BuyerMessage;
import com.sellerdashboard.model.BuyerQuestion;
import com.sellerdashboard.model.SellerAnswer;
import com.sellerdashboard.model.AnswerResponse;
import com.sellerdashboard.model.BuyerMessageResponse;
import com.sellerdashboard.model.QuestionResponse;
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
