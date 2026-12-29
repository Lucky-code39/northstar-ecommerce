
package com.lucky.ecommerce_api.exception;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
public class PersistenceExceptionTranslator {

    public DuplicateResourceException translateDuplicate(
            String resourceDescription,
            String expectedConstraint,
            DataIntegrityViolationException cause
    ) {
        if (!isExpectedConstraint(cause, expectedConstraint)) {
            throw cause;
        }

        return new DuplicateResourceException(
                resourceDescription + " already exists",
                cause
        );
    }

    private boolean isExpectedConstraint(
            Throwable exception,
            String expectedConstraint
    ) {
        Throwable current = exception;

        while (current != null) {
            if (current instanceof ConstraintViolationException violation) {
                String constraintName = violation.getConstraintName();

                return constraintName != null
                        && constraintName.equalsIgnoreCase(expectedConstraint);
            }

            current = current.getCause();
        }

        return false;
    }
}
