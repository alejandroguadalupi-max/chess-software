package software.ulpgc.chess.backend.adapter.in.http;

import software.ulpgc.chess.backend.adapter.in.http.dto.ErrorDto;
import software.ulpgc.chess.backend.application.RoomNotFoundException;
import software.ulpgc.chess.backend.domain.exception.GameNotStartedException;
import software.ulpgc.chess.backend.domain.exception.GameOverException;
import software.ulpgc.chess.backend.domain.exception.IllegalMoveException;
import software.ulpgc.chess.backend.domain.exception.InvalidInputException;
import software.ulpgc.chess.backend.domain.exception.NotAParticipantException;
import software.ulpgc.chess.backend.domain.exception.NotYourTurnException;
import software.ulpgc.chess.backend.domain.exception.RoomFullException;

import java.util.Map;

public final class ErrorMapper {
    private static final int INTERNAL_ERROR = 500;
    private static final Map<Class<? extends Exception>, Integer> STATUS_BY_ERROR = Map.of(
            InvalidInputException.class, 400,
            NotAParticipantException.class, 403,
            RoomNotFoundException.class, 404,
            RoomFullException.class, 409,
            GameNotStartedException.class, 409,
            GameOverException.class, 409,
            NotYourTurnException.class, 409,
            IllegalMoveException.class, 422);

    public ApiResponse toResponse(Exception error) {
        int status = STATUS_BY_ERROR.getOrDefault(error.getClass(), INTERNAL_ERROR);
        if (status == INTERNAL_ERROR) {
            System.err.println("Error inesperado: " + error);
            return new ApiResponse(status, new ErrorDto(status, "Error interno del servidor."));
        }
        return new ApiResponse(status, new ErrorDto(status, error.getMessage()));
    }

    public ApiResponse notFound() {
        return new ApiResponse(404, new ErrorDto(404, "La ruta solicitada no existe."));
    }

    public ApiResponse methodNotAllowed() {
        return new ApiResponse(405, new ErrorDto(405, "Método HTTP no permitido en esta ruta."));
    }
}
