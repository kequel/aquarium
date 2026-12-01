package pl.edu.pg.eti.kask.aquarium.fish.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Own Bean Validation constraint: a species name starts with a capital letter and contains only letters,
 * spaces and hyphens (e.g. "Neon Innesa", "Gupik Endlera"). Checked by {@link SpeciesNameValidator}.
 */
@Constraint(validatedBy = SpeciesNameValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface SpeciesName {

    String message() default "{fish.species.name}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
