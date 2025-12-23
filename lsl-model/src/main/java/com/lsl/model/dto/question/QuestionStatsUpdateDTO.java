package com.lsl.model.dto.question;
import lombok.Data;
@Data
public class QuestionStatsUpdateDTO {
    private Long id;
    private Integer submitNum;
    private Integer acceptedNum;
    private Integer thumbNum;
    private Integer favourNum;
}