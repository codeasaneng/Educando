package pt.educando.core.exception;

import lombok.Getter;

/**
 * Excepção de regras de negócio (422 Unprocessable Entity).
 *
 * <p>Usada quando a operação é sintacticamente válida mas viola
 * uma regra de negócio (ex: aluno já inscrito na turma).</p>
 */
@Getter
public class BusinessException extends RuntimeException {

    private final String code;

    public BusinessException(String message) {
        super(message);
        this.code = null;
    }

    public BusinessException(String message, String code) {
        super(message);
        this.code = code;
    }
}
