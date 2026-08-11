package com.elham.teachersmanagementapi.domain.entity;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * NEW CONCEPT: composite primary key for test_completion (test_id + student_id),
 * matching Flutter's PRIMARY KEY(test_id, student_id).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class TestCompletionId implements Serializable {

    private Long test;
    private Long student;
}
