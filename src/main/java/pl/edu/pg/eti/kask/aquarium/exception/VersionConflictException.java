package pl.edu.pg.eti.kask.aquarium.exception;

import jakarta.ejb.ApplicationException;

/**
 * The object was changed by somebody else after it had been read (optimistic locking): the version sent
 * is not the current version in the database, so the changes were not saved.
 */
@ApplicationException(rollback = true)
public class VersionConflictException extends RuntimeException {

    public VersionConflictException(String message) {
        super(message);
    }
}
