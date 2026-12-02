package cl.mastermartini.ms_suscripciones.dto;

import cl.mastermartini.ms_suscripciones.model.Plan;

public record PlanResponse(
        Plan plan,
        String nombre,
        int precio,
        int meses
) {

    public static PlanResponse desde(Plan plan) {
        return new PlanResponse(plan, plan.getNombre(), plan.getPrecio(), plan.getMeses());
    }
}
