package cl.mastermartini.ms_suscripciones.controller;

import cl.mastermartini.ms_suscripciones.dto.PlanResponse;
import cl.mastermartini.ms_suscripciones.model.Plan;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/planes")
public class PlanController {

    @GetMapping
    public List<PlanResponse> listar() {
        return Arrays.stream(Plan.values()).map(PlanResponse::desde).toList();
    }
}
