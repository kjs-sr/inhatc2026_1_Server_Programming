package com.svfinal.main.quiz;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("OX")
@Getter
@Setter
public class OxQuiz extends Quiz {

    @Column(nullable = true)
    private boolean isTrue;
}
