package com.svfinal.main.quiz;

import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("MULTIPLE")
@Getter
@Setter
public class MultipleChoiceQuiz extends Quiz{
	@ElementCollection
    @CollectionTable(
        name = "quiz_options", 
        joinColumns = @JoinColumn(name = "quiz_id")
    )
    @Column(name = "option_text")
    private List<String> options;

    @Column(nullable = true)
    private Integer correctOptionIndex;
}
