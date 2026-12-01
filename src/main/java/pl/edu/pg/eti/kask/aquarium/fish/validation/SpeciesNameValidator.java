package pl.edu.pg.eti.kask.aquarium.fish.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Checks {@link SpeciesName}. An empty value is accepted here, it is reported by {@code @NotBlank}.
 */
public class SpeciesNameValidator implements ConstraintValidator<SpeciesName, String> {

    /** A capital letter, then letters, spaces or hyphens (also Polish letters). */
    private static final Pattern NAME = Pattern.compile("\\p{Lu}[\\p{L} -]*");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || value.isBlank() || NAME.matcher(value.strip()).matches();
    }
}
