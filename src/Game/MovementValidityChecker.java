package Game;

import Figures.Figure;
import Tools.CoordinateHelper;

public class MovementValidityChecker {

    CoordinateHelper coordinateHelper = new CoordinateHelper();

    private final ChessBoard currentBoard;
    private final Figure currentFigure;

    private final int currentX;
    private final int currentY;
    private final int targetX;
    private final int targetY;

    private final int xDiff;
    private final int yDiff;
    private final int yDiffRaw;

    public MovementValidityChecker(ChessBoard chessBoard, Figure currentFigure,
                                   int targetIndex) {
        this.currentBoard = chessBoard;
        this.currentFigure = currentFigure;

        currentX = currentFigure.getXPosition();
        currentY = currentFigure.getYPosition();
        targetX = coordinateHelper.convertIndextoX(targetIndex);
        targetY = coordinateHelper.convertIndextoY(targetIndex);

        xDiff = coordinateHelper.getAdjustedDiff(targetX, currentX);
        yDiff = coordinateHelper.getAdjustedDiff(targetY, currentY);
        yDiffRaw = coordinateHelper.getRawDiff(targetY, currentY);
    }
    public boolean canCapture() {
        return currentBoard.getFigureAt(targetX, targetY) != null;
    }
    public boolean canEnPassant() {
        return currentBoard.getFigureAt(targetX, currentY) != null
                && currentBoard.getFigureAt(targetX, currentY)
                .eligibleForEnPassant();
    }
    public boolean diagonalMove() {
        return xDiff == yDiff;
    }
    public boolean orthogonalMove() {
        return xDiff == 0 || yDiff == 0;
    }
    public boolean lShapedMove() {
        return xDiff + yDiff == 3 && xDiff != 0 && yDiff != 0;
    }
    public boolean canCastle() {
        return canCastleKingside() || canCastleQueenside();
    }
    public boolean orthogonalCollision() {
        return verticalCollisionNeg() || verticalCollisionPos()
                || horizontalCollisionNeg() || horizontalCollisionPos();
    }
    public boolean diagonalCollision() {
        return diagonalCollisionPosPos() || diagonalCollisionNegNeg()
                || diagonalCollisionPosNeg() || diagonalCollisionNegPos();
    }
    public boolean hasLength(int moveLength) {
        return xDiff <= moveLength && yDiff <= moveLength;
    }

    public boolean hasExactLength(int moveLength) {
        return xDiff == moveLength || yDiff == moveLength;
    }

    private boolean verticalCollisionNeg() {
        if (targetY < currentY && targetX == currentX) {
            for (int i = yDiff - 1; i > 0; i--) {
                Figure collisionFigure = currentBoard.getFigureAt(currentX,
                        currentY - i);
                if (collisionFigure != null) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean verticalCollisionPos() {
        if (targetY > currentY && targetX == currentX) {
            for (int i = 1; i < yDiff; i++) {
                Figure collisionFigure = currentBoard.getFigureAt(currentX,
                        currentY + i);
                if (collisionFigure != null) {
                    return true;
                }
            }
        }
        return false;
    }
    private boolean horizontalCollisionNeg() {
        if (targetX < currentX && targetY == currentY) {
            for (int i = xDiff - 1; i > 0; i--) {
                Figure collisionFigure = currentBoard.getFigureAt(currentX - i,
                        currentY);
                if (collisionFigure != null) {
                    return true;
                }
            }
        }
        return false;
    }
    private boolean horizontalCollisionPos() {
        if (targetX > currentX && targetY == currentY) {
            for (int i = 1; i < xDiff; i++) {
                Figure collisionFigure = currentBoard.getFigureAt(currentX + i,
                        currentY);
                if (collisionFigure != null) {
                    return true;
                }
            }
        }
        return false;
    }
    private boolean diagonalCollisionNegPos() {
        if (targetX < currentX && targetY > currentY) {
            for (int i = xDiff - 1; i > 0; i--) {
                Figure collisionFigure = currentBoard.getFigureAt(currentX - i,
                        currentY + i);
                if (collisionFigure != null) {
                    return true;
                }
            }
        }
        return false;
    }
    private boolean diagonalCollisionPosNeg() {
        if (targetX > currentX && targetY < currentY) {
            for (int i = 1; i < xDiff; i++) {
                Figure collisionFigure = currentBoard.getFigureAt(currentX + i,
                        currentY - i);
                if (collisionFigure != null) {
                    return true;
                }
            }
        }
        return false;
    }
    private boolean diagonalCollisionNegNeg() {
        if (targetX < currentX && targetY < currentY) {
            for (int i = xDiff - 1; i > 0; i--) {
                Figure collisionFigure = currentBoard.getFigureAt(currentX - i,
                        currentY - i);
                if (collisionFigure != null) {
                    return true;
                }
            }
        }
        return false;
    }
    private boolean diagonalCollisionPosPos() {
        if (targetX > currentX && targetY > currentY) {
            for (int i = 1; i < xDiff; i++) {
                Figure collisionFigure = currentBoard.getFigureAt(currentX + i,
                        currentY + i);
                if (collisionFigure != null) {
                    return true;
                }
            }
        }
        return false;
    }
    private boolean castlingCollisionKingside() {
        for (int i = currentX + 1; i < 7; i++) {
            Figure collisionFigure = currentBoard.getFigureAt(i, currentY);
            if (collisionFigure != null) {
                return true;
            }
        }
        return false;
    }
    private boolean castlingCollisionQueenside() {
        for (int i = currentX - 1; i > 0; i--) {
            Figure collisionFigure = currentBoard.getFigureAt(i, currentY);
            if (collisionFigure != null) {
                return true;
            }
        }
        return false;
    }
//todo: squares between king and rook cant be under attack, more movesimulator antics
    private boolean canCastleKingside() {
        if (!currentFigure.hasMoved() && !castlingCollisionKingside()) {
            if (targetY == currentY && targetX == currentX + 2) {
                if (currentX + 2 < 8) {
                    Figure towerFigure = currentBoard.getFigureAt(currentX + 3,
                            currentY);
                    return towerFigure != null && !towerFigure.hasMoved();
                }
            }
        }
        return false;
    }
    private boolean canCastleQueenside() {
        if (!currentFigure.hasMoved() && !castlingCollisionQueenside()) {
            if (targetY == currentY && targetX == currentX - 2) {
                if (currentX - 4 >= 0) {
                    Figure towerFigure = currentBoard.getFigureAt(currentX - 4, currentY);
                    return towerFigure != null && !towerFigure.hasMoved();
                }
            }
        }
        return false;
    }
    public boolean isForwardMove(int figureColor) {
        if (yDiffRaw > 0 && figureColor == 0) {
            return true;
        }
        return yDiffRaw < 0 && figureColor == 1;
    }
}
