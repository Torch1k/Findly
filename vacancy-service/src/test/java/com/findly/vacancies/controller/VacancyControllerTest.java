package com.findly.vacancies.controller;

import com.findly.vacancies.service.VacancyService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VacancyControllerTest {

    @Test
    void shouldReturnEmptyListWhenThereAreNoVacancies() {
        VacancyService vacancyService = mock(VacancyService.class);
        when(vacancyService.getAllVacancies()).thenReturn(List.of());

        VacancyController controller = new VacancyController(vacancyService);

        assertTrue(controller.getAllVacancies().isEmpty());
    }
}
