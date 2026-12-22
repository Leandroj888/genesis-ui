package local.genesis.validation;

import jakarta.validation.Validator;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.groups.Default;
import java.util.Objects;
import java.util.Optional;
import local.genesis.core.metadata.*;

public final class JakartaValidationContributor implements MetadataContributor {
  private final Validator validator;
  private final TypeInference inference = new TypeInference();

  public JakartaValidationContributor(Validator validator) {
    this.validator = Objects.requireNonNull(validator);
  }

  @Override
  public Optional<PropertyMetadata> contribute(Class<?> owner, String name, Class<?> javaType) {
    var descriptor = validator.getConstraintsForClass(owner).getConstraintsForProperty(name);
    if (descriptor == null) return Optional.empty();
    var notEmpty =
        descriptor.getConstraintDescriptors().stream()
            .anyMatch(
                constraint ->
                    constraint.getAnnotation().annotationType() == NotEmpty.class
                        && constraint.getGroups().contains(Default.class));
    if (!notEmpty) return Optional.empty();
    if (javaType != String.class)
      throw new IllegalArgumentException("NotEmpty suportado apenas em String na PoC.");
    return Optional.of(inference.infer(name, javaType).withNotEmpty());
  }
}
