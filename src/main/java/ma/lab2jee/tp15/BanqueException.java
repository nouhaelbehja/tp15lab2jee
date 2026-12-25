package ma.lab2jee.tp15;

import org.springframework.graphql.execution.ErrorType;

final class BanqueException extends RuntimeException {

    final ErrorType type;
    final String code;

    private BanqueException(ErrorType type, String code, String message) {
        super(message);
        this.type = type;
        this.code = code;
    }

    static BanqueException introuvable(long id) {
        return new BanqueException(ErrorType.NOT_FOUND, "COMPTE_INTROUVABLE", "Compte " + id + " introuvable.");
    }

    static BanqueException invalide(String code, String message) {
        return new BanqueException(ErrorType.BAD_REQUEST, code, message);
    }
}
