package com.epitech.chess;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Optional;


public class ChessGame extends Application {

    private static final int BOARD_SIZE = Board.BOARD_SIZE;
    private static final int SQUARE_SIZE = 75;
    private final StackPane[][] squarePanes = new StackPane[BOARD_SIZE][BOARD_SIZE];
    private Board board;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private final ArrayList<int[]> highlightedMoves = new ArrayList<>();
    private Label statusLabel;
    private Label whiteTimerLabel;
    private Label blackTimerLabel;
    private FlowPane whiteCapturedPane;
    private FlowPane blackCapturedPane;
    private final BooleanProperty gameOverProperty = new SimpleBooleanProperty(this, "gameOver", false);
    private Button resignButton;
    private Button offerDrawButton;

    // Timer variables
    private int whiteTimeSeconds = 600;
    private int blackTimeSeconds = 600;
    private Timeline gameTimer;
    private boolean timerRunning = false;

    // Captured pieces
    private final ArrayList<Piece> whiteCaptured = new ArrayList<>();
    private final ArrayList<Piece> blackCaptured = new ArrayList<>();

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Epitchess");


        try {
            Image icon = new Image(getClass().getResourceAsStream("/icon.jpg"));
            primaryStage.getIcons().add(icon);
        } catch (Exception e) {
            System.err.println("Cannot load icon.jpg");
        }



        Scene menuScene = createMenuScene(primaryStage);
        primaryStage.setScene(menuScene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    private Scene createMenuScene(Stage primaryStage) {
        VBox menuLayout = new VBox(30);
        menuLayout.setAlignment(Pos.TOP_LEFT);
        menuLayout.setPadding(new Insets(50, 0, 0, 100)); // T, R, B, L
        menuLayout.setStyle("-fx-background-color: #1a1a1a;");

        ImageView logoView = null;
        try {
            Image logo = new Image(getClass().getResourceAsStream("/logo.png"));
            logoView = new ImageView(logo);
            logoView.setFitHeight(120);
            logoView.setPreserveRatio(true);
            HBox logoWrapper = new HBox(logoView);
            logoWrapper.setAlignment(Pos.CENTER);
            menuLayout.getChildren().add(logoWrapper); // Logo added here
        } catch (Exception e) {
            System.err.println("Cannot load logo.png");
        }
        
        Button newGameButton = new Button("New Game");
        styleButton(newGameButton, "#4CAF50");
        newGameButton.setPrefWidth(200);
        newGameButton.setOnAction(e -> {
            primaryStage.setScene(createGameScene());
            Platform.runLater(() -> {
                primaryStage.setMaximized(false);
                primaryStage.setMaximized(true);
            });
        });

        Button quitButton = new Button("Quit");
        styleButton(quitButton, "#f44336");
        quitButton.setPrefWidth(200);
        quitButton.setOnAction(e -> Platform.exit());
        
        VBox buttonBox = new VBox(15, newGameButton, quitButton);
        buttonBox.setAlignment(Pos.CENTER);

        menuLayout.getChildren().add(buttonBox); // Add buttonBox directly
        
        return new Scene(menuLayout);
    }

    private Scene createGameScene() {
        GridPane chessBoard = new GridPane();
        board = new Board();

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                final int r = row;
                final int c = col;
                StackPane squarePane = new StackPane();
                Rectangle square = new Rectangle(SQUARE_SIZE, SQUARE_SIZE);
                if ((row + col) % 2 == 0) {
                    square.setFill(Color.WHITE);
                } else {
                    square.setFill(Color.BLUE);
                }
                squarePane.getChildren().add(square);
                squarePane.setOnMouseClicked(event -> handleSquareClick(r, c));

                squarePanes[row][col] = squarePane;
                chessBoard.add(squarePane, col, row);
            }
        }

        refreshBoard();

        StackPane boardWithBorder = new StackPane(chessBoard);
        boardWithBorder.setStyle("-fx-padding: 15; -fx-background-color: #3C3C3C;");
        boardWithBorder.setMaxSize(javafx.scene.layout.Region.USE_PREF_SIZE, javafx.scene.layout.Region.USE_PREF_SIZE);

        BorderPane root = new BorderPane();

        // Top: Logo
        try {
            Image logo = new Image(getClass().getResourceAsStream("/logo.png"));
            ImageView logoView = new ImageView(logo);
            logoView.setFitHeight(50);
            logoView.setPreserveRatio(true);

            HBox topContainer = new HBox(logoView);
            topContainer.setAlignment(Pos.CENTER);
            topContainer.setStyle("-fx-padding: 8; -fx-background-color: #1a1a1a;");
            root.setTop(topContainer);
        } catch (Exception e) {
            System.err.println("Cannot load logo.png");
        }

        // Left side: Black player info
        VBox leftPanel = createPlayerPanel("BLACK", blackTimerLabel = new Label("10:00"),
                blackCapturedPane = new FlowPane());
        leftPanel.setStyle("-fx-background-color: #2d2d2d; -fx-padding: 20;");
        root.setLeft(leftPanel);

        // Right side: White player info
        VBox rightPanel = createPlayerPanel("WHITE", whiteTimerLabel = new Label("10:00"),
                whiteCapturedPane = new FlowPane());
        rightPanel.setStyle("-fx-background-color: #2d2d2d; -fx-padding: 20;");
        root.setRight(rightPanel);

        // Center the board
        StackPane centerContainer = new StackPane(boardWithBorder);
        centerContainer.setStyle("-fx-background-color: #1a1a1a;");
        root.setCenter(centerContainer);

        // Bottom: Status and controls
        VBox bottomContainer = createBottomPanel();
        root.setBottom(bottomContainer);

        Scene scene = new Scene(root);

        startTimer();
        
        return scene;
    }

    private VBox createPlayerPanel(String playerName, Label timerLabel, FlowPane capturedPane) {
        VBox panel = new VBox(10);
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setPrefWidth(180);

        Label nameLabel = new Label(playerName);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        nameLabel.setTextFill(Color.WHITE);

        timerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        timerLabel.setTextFill(Color.web("#FFD700"));
        timerLabel.setStyle(
                "-fx-background-color: #1a1a1a; -fx-padding: 8; -fx-background-radius: 8; -fx-border-color: #FFD700; -fx-border-width: 2;");

        Label capturedLabel = new Label("Captured:");
        capturedLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        capturedLabel.setTextFill(Color.LIGHTGRAY);

        capturedPane.setPrefWrapLength(150);
        capturedPane.setHgap(5);
        capturedPane.setVgap(5);
        capturedPane.setStyle(
                "-fx-background-color: #1a1a1a; -fx-padding: 8; -fx-background-radius: 5; -fx-border-color: #444444; -fx-border-width: 1;");
        capturedPane.setMinHeight(120);
        capturedPane.setMaxHeight(250);

        panel.getChildren().addAll(nameLabel, timerLabel, capturedLabel, capturedPane);
        return panel;
    }

    private VBox createBottomPanel() {
        VBox container = new VBox(8);
        container.setAlignment(Pos.CENTER);
        container.setStyle("-fx-padding: 10; -fx-background-color: #1a1a1a;");

        statusLabel = new Label("White's Turn");
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        statusLabel.setTextFill(Color.WHITE);
        statusLabel.setStyle("-fx-background-color: #1565C0; -fx-padding: 8 25; -fx-background-radius: 8;");

        HBox buttonBox = new HBox(12);
        buttonBox.setAlignment(Pos.CENTER);

        Button newGameButton = new Button("New Game");
        resignButton = new Button("Resign");
        offerDrawButton = new Button("Offer Draw");

        resignButton.disableProperty().bind(gameOverProperty);
        offerDrawButton.disableProperty().bind(gameOverProperty);

        styleButton(newGameButton, "#4CAF50");
        styleButton(resignButton, "#f44336");
        styleButton(offerDrawButton, "#2196F3");

        newGameButton.setOnAction(e -> {
            resetGame();
            Platform.runLater(() -> {
                Stage stage = (Stage) squarePanes[0][0].getScene().getWindow();
                stage.setMaximized(false);
                stage.setMaximized(true);
            });
        });
        resignButton.setOnAction(e -> handleResign());
        offerDrawButton.setOnAction(e -> handleOfferDraw());

        buttonBox.getChildren().addAll(newGameButton, resignButton, offerDrawButton);

        container.getChildren().addAll(statusLabel, buttonBox);
        return container;
    }

    private void styleButton(Button button, String color) {
        button.setStyle(
                "-fx-background-color: " + color + "; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 13px; " +
                        "-fx-padding: 8 20; " +
                        "-fx-background-radius: 6; " +
                        "-fx-cursor: hand;");
        button.setOnMouseEntered(e -> button.setOpacity(0.8));
        button.setOnMouseExited(e -> button.setOpacity(1.0));
    }

    private void startTimer() {
        if (gameTimer != null) {
            gameTimer.stop();
        }
        gameTimer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (!gameOverProperty.get() && timerRunning) {
                if (board.getCurrentPlayer() == Piece.PieceColor.WHITE) {
                    whiteTimeSeconds--;
                    updateTimerLabel(whiteTimerLabel, whiteTimeSeconds);
                    if (whiteTimeSeconds <= 0) {
                        endGameByTimeout(Piece.PieceColor.WHITE);
                    }
                } else {
                    blackTimeSeconds--;
                    updateTimerLabel(blackTimerLabel, blackTimeSeconds);
                    if (blackTimeSeconds <= 0) {
                        endGameByTimeout(Piece.PieceColor.BLACK);
                    }
                }
            }
        }));
        gameTimer.setCycleCount(Timeline.INDEFINITE);
        gameTimer.play();
        timerRunning = true;
    }

    private void updateTimerLabel(Label label, int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        String time = String.format("%d:%02d", minutes, secs);
        label.setText(time);

        if (seconds <= 30) {
            label.setTextFill(Color.RED);
        } else if (seconds <= 60) {
            label.setTextFill(Color.ORANGE);
        } else {
            label.setTextFill(Color.web("#FFD700"));
        }
    }

    private void endGameByTimeout(Piece.PieceColor loser) {
        gameOverProperty.set(true);
        timerRunning = false;
        Piece.PieceColor winner = (loser == Piece.PieceColor.WHITE) ? Piece.PieceColor.BLACK : Piece.PieceColor.WHITE;
        statusLabel.setText("Time's up! " + winner + " wins!");
        statusLabel.setStyle(
                "-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-padding: 15 40; -fx-background-radius: 10;");
        showGameOverDialog(winner + " wins by timeout!");
    }

    private void updateCapturedPieces(Piece capturedPiece) {
        if (capturedPiece == null)
            return;

        if (capturedPiece.getColor() == Piece.PieceColor.WHITE) {
            whiteCaptured.add(capturedPiece);
            displayCapturedPiece(whiteCapturedPane, capturedPiece);
        } else {
            blackCaptured.add(capturedPiece);
            displayCapturedPiece(blackCapturedPane, capturedPiece);
        }
    }

    private void displayCapturedPiece(FlowPane pane, Piece piece) {
        try {
            ImageView pieceView = new ImageView(getPieceImage(piece));
            pieceView.setFitWidth(30);
            pieceView.setFitHeight(30);
            pieceView.setPreserveRatio(true);
            pane.getChildren().add(pieceView);
        } catch (Exception e) {
            System.err.println("Cannot display captured piece");
        }
    }

    private void handleSquareClick(int row, int col) {
        if (gameOverProperty.get()) {
            return;
        }

        if (selectedRow == -1) {
            Piece clickedPiece = board.getPiece(row, col);
            if (clickedPiece != null && clickedPiece.getColor() == board.getCurrentPlayer()) {
                selectedRow = row;
                selectedCol = col;
                highlightSquare(row, col, true);
                highlightPossibleMoves(row, col);
            }
        } else {
            Piece targetPiece = board.getPiece(row, col);
            Piece selectedPiece = board.getPiece(selectedRow, selectedCol);
            if (targetPiece != null && targetPiece.getColor() == selectedPiece.getColor()
                    && (row != selectedRow || col != selectedCol)) {
                highlightSquare(selectedRow, selectedCol, false);
                selectedRow = row;
                selectedCol = col;
                highlightSquare(row, col, true);
                highlightPossibleMoves(row, col);
                return;
            }

            // Store captured piece before move
            Piece capturedPiece = board.getPiece(row, col);

            boolean moveWasMade = board.movePiece(selectedRow, selectedCol, row, col);

            if (moveWasMade) {
                // Add captured piece to display
                if (capturedPiece != null) {
                    updateCapturedPieces(capturedPiece);
                }

                highlightSquare(selectedRow, selectedCol, false);
                selectedRow = -1;
                selectedCol = -1;

                Piece movedPiece = board.getPiece(row, col);
                if (movedPiece != null && movedPiece.getType() == Piece.PieceType.PAWN) {
                    if (movedPiece.getColor() == Piece.PieceColor.WHITE && row == 0) {
                        handlePromotion(row, col);
                    } else if (movedPiece.getColor() == Piece.PieceColor.BLACK && row == 7) {
                        handlePromotion(row, col);
                    }
                }

                refreshBoard();
                updateStatus();
            } else {
                highlightSquare(selectedRow, selectedCol, false);
                clearMoveHighlights();
                selectedRow = -1;
                selectedCol = -1;
            }
        }
    }

    private void handlePromotion(int row, int col) {
        // Pause the timer during promotion
        boolean wasTimerRunning = timerRunning;
        timerRunning = false;

        // Create custom promotion dialog
        Stage promotionStage = new Stage();
        promotionStage.setTitle("Pawn Promotion");
        promotionStage.initOwner(((Stage) squarePanes[0][0].getScene().getWindow()));
        promotionStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        promotionStage.setResizable(false);

        VBox dialogBox = new VBox(20);
        dialogBox.setAlignment(Pos.CENTER);
        dialogBox.setStyle("-fx-background-color: #2d2d2d; -fx-padding: 30;");

        Label titleLabel = new Label("Choose your promotion:");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.WHITE);

        HBox piecesBox = new HBox(15);
        piecesBox.setAlignment(Pos.CENTER);

        Piece.PieceColor color = board.getPiece(row, col).getColor();

        // Create buttons with piece images
        Button queenBtn = createPromotionButton(Piece.PieceType.QUEEN, color, promotionStage, row, col);
        Button rookBtn = createPromotionButton(Piece.PieceType.ROOK, color, promotionStage, row, col);
        Button bishopBtn = createPromotionButton(Piece.PieceType.BISHOP, color, promotionStage, row, col);
        Button knightBtn = createPromotionButton(Piece.PieceType.KNIGHT, color, promotionStage, row, col);

        piecesBox.getChildren().addAll(queenBtn, rookBtn, bishopBtn, knightBtn);
        dialogBox.getChildren().addAll(titleLabel, piecesBox);

        Scene dialogScene = new Scene(dialogBox);
        promotionStage.setScene(dialogScene);
        promotionStage.setOnHidden(e -> {
            if (wasTimerRunning && !gameOverProperty.get()) {
                timerRunning = true;
            }
        });
        promotionStage.showAndWait();
    }

    private Button createPromotionButton(Piece.PieceType type, Piece.PieceColor color, Stage stage, int row, int col) {
        Button button = new Button();
        button.setStyle(
                "-fx-background-color: #1a1a1a; -fx-padding: 15; -fx-border-color: #FFD700; -fx-border-width: 2; -fx-background-radius: 10; -fx-border-radius: 10;");

        try {
            Piece tempPiece = new Piece(type, color);
            ImageView pieceImage = new ImageView(getPieceImage(tempPiece));
            pieceImage.setFitWidth(60);
            pieceImage.setFitHeight(60);
            pieceImage.setPreserveRatio(true);
            button.setGraphic(pieceImage);
        } catch (Exception e) {
            button.setText(type.toString());
            button.setTextFill(Color.WHITE);
        }

        button.setOnMouseEntered(e -> button.setStyle(
                "-fx-background-color: #FFD700; -fx-padding: 15; -fx-border-color: #FFD700; -fx-border-width: 2; -fx-background-radius: 10; -fx-border-radius: 10;"));
        button.setOnMouseExited(e -> button.setStyle(
                "-fx-background-color: #1a1a1a; -fx-padding: 15; -fx-border-color: #FFD700; -fx-border-width: 2; -fx-background-radius: 10; -fx-border-radius: 10;"));

        button.setOnAction(e -> {
            board.promotePawn(row, col, type);
            stage.close();
            refreshBoard();
        });

        return button;
    }

    private void updateStatus() {
        Piece.PieceColor currentPlayer = board.getCurrentPlayer();
        Piece.PieceColor previousPlayer = (currentPlayer == Piece.PieceColor.WHITE) ? Piece.PieceColor.BLACK
                : Piece.PieceColor.WHITE;

        if (board.isCheckmate(currentPlayer)) {
            statusLabel.setText("Checkmate! " + previousPlayer + " wins!");
            statusLabel.setStyle(
                    "-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-padding: 15 40; -fx-background-radius: 10;");
            gameOverProperty.set(true);
            timerRunning = false;
            showGameOverDialog(previousPlayer + " wins by checkmate!");
        } else if (board.isStalemate(currentPlayer)) {
            statusLabel.setText("Stalemate! It's a draw.");
            statusLabel.setStyle(
                    "-fx-background-color: #FF9800; -fx-text-fill: white; -fx-padding: 15 40; -fx-background-radius: 10;");
            gameOverProperty.set(true);
            timerRunning = false;
            showGameOverDialog("Game ended in stalemate!");
        } else if (board.isKingInCheck(currentPlayer)) {
            statusLabel.setText(currentPlayer + "'s Turn - CHECK!");
            statusLabel.setStyle(
                    "-fx-background-color: #f44336; -fx-text-fill: white; -fx-padding: 15 40; -fx-background-radius: 10;");
            // Timer continues during check - it's not game over
        } else {
            statusLabel.setText(currentPlayer + "'s Turn");
            statusLabel.setStyle(
                    "-fx-background-color: #1565C0; -fx-text-fill: white; -fx-padding: 15 40; -fx-background-radius: 10;");
        }
    }

    private void showGameOverDialog(String message) {
        Platform.runLater(() -> {
            Stage gameOverStage = new Stage();
            gameOverStage.setTitle("Game Over");
            gameOverStage.initOwner(((Stage) squarePanes[0][0].getScene().getWindow()));
            gameOverStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            gameOverStage.setResizable(false);

            VBox dialogBox = new VBox(25);
            dialogBox.setAlignment(Pos.CENTER);
            dialogBox.setStyle("-fx-background-color: #2d2d2d; -fx-padding: 40;");

            Label titleLabel = new Label("Game Over!");
            titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
            titleLabel.setTextFill(Color.web("#FFD700"));

            Label messageLabel = new Label(message);
            messageLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 18));
            messageLabel.setTextFill(Color.WHITE);
            messageLabel.setWrapText(true);
            messageLabel.setMaxWidth(300);
            messageLabel.setAlignment(Pos.CENTER);

            HBox buttonBox = new HBox(20);
            buttonBox.setAlignment(Pos.CENTER);

            Button replayButton = new Button("Play Again");
            Button quitButton = new Button("Quit");

            styleButton(replayButton, "#4CAF50");
            styleButton(quitButton, "#f44336");

            replayButton.setOnAction(e -> {
                gameOverStage.close();
                resetGame();
                Platform.runLater(() -> {
                    Stage stage = (Stage) squarePanes[0][0].getScene().getWindow();
                    stage.setMaximized(false);
                    stage.setMaximized(true);
                });
            });

            quitButton.setOnAction(e -> {
                gameOverStage.close();
                Platform.exit();
            });

            Button mainMenuButton = new Button("Main Menu");
            styleButton(mainMenuButton, "#2196F3");
            mainMenuButton.setOnAction(e -> {
                gameOverStage.close();
                Stage mainStage = (Stage) squarePanes[0][0].getScene().getWindow();
                mainStage.setScene(createMenuScene(mainStage));
                Platform.runLater(() -> {
                    mainStage.setMaximized(false);
                    mainStage.setMaximized(true);
                });
            });

            buttonBox.getChildren().addAll(replayButton, mainMenuButton, quitButton);
            dialogBox.getChildren().addAll(titleLabel, messageLabel, buttonBox);

            Scene dialogScene = new Scene(dialogBox);
            gameOverStage.setScene(dialogScene);
            gameOverStage.showAndWait();
        });
    }

    private void handleResign() {
        if (!gameOverProperty.get()) {
            Piece.PieceColor winner = (board.getCurrentPlayer() == Piece.PieceColor.WHITE) ? Piece.PieceColor.BLACK
                    : Piece.PieceColor.WHITE;
            gameOverProperty.set(true);
            timerRunning = false;
            statusLabel.setText(board.getCurrentPlayer() + " resigned. " + winner + " wins!");
            statusLabel.setStyle(
                    "-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-padding: 15 40; -fx-background-radius: 10;");
            showGameOverDialog(winner + " wins by resignation!");
        }
    }

    private void handleOfferDraw() {
        if (!gameOverProperty.get()) {
            showDrawOfferDialog();
        }
    }

    private void showDrawOfferDialog() {
        // Pause timer while dialog is open
        boolean wasTimerRunning = timerRunning;
        timerRunning = false;

        Stage drawOfferStage = new Stage();
        drawOfferStage.setTitle("Draw Offer");
        drawOfferStage.initOwner((Stage) squarePanes[0][0].getScene().getWindow());
        drawOfferStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        drawOfferStage.setResizable(false);

        VBox dialogBox = new VBox(25);
        dialogBox.setAlignment(Pos.CENTER);
        dialogBox.setStyle("-fx-background-color: #2d2d2d; -fx-padding: 40;");

        Label titleLabel = new Label("Draw Offer");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#FFD700"));

        Piece.PieceColor offeringPlayer = board.getCurrentPlayer();
        Piece.PieceColor otherPlayer = (offeringPlayer == Piece.PieceColor.WHITE) ? Piece.PieceColor.BLACK : Piece.PieceColor.WHITE;
        Label messageLabel = new Label(otherPlayer + ", do you accept the draw offer from " + offeringPlayer + "?");
        messageLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 18));
        messageLabel.setTextFill(Color.WHITE);
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(350);
        messageLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button acceptButton = new Button("Accept");
        Button declineButton = new Button("Decline");

        styleButton(acceptButton, "#4CAF50"); // Green
        styleButton(declineButton, "#f44336"); // Red

        acceptButton.setOnAction(e -> {
            drawOfferStage.close();
            gameOverProperty.set(true);
            statusLabel.setText("Game drawn by agreement");
            statusLabel.setStyle(
                    "-fx-background-color: #FF9800; -fx-text-fill: white; -fx-padding: 15 40; -fx-background-radius: 10;");
            showGameOverDialog("Game drawn by agreement");
        });

        declineButton.setOnAction(e -> {
            drawOfferStage.close();
        });

        drawOfferStage.setOnHidden(e -> {
            if (!gameOverProperty.get() && wasTimerRunning) {
                timerRunning = true;
            }
        });

        buttonBox.getChildren().addAll(acceptButton, declineButton);
        dialogBox.getChildren().addAll(titleLabel, messageLabel, buttonBox);

        Scene dialogScene = new Scene(dialogBox);
        drawOfferStage.setScene(dialogScene);
        drawOfferStage.showAndWait();
    }

    private void resetGame() {
        board = new Board();
        gameOverProperty.set(false);
        selectedRow = -1;
        selectedCol = -1;
        whiteTimeSeconds = 600;
        blackTimeSeconds = 600;
        whiteCaptured.clear();
        blackCaptured.clear();
        whiteCapturedPane.getChildren().clear();
        blackCapturedPane.getChildren().clear();
        updateTimerLabel(whiteTimerLabel, whiteTimeSeconds);
        updateTimerLabel(blackTimerLabel, blackTimeSeconds);
        timerRunning = true;
        refreshBoard();
        updateStatus();
    }



    private void highlightPossibleMoves(int fromRow, int fromCol) {
        clearMoveHighlights();
        ArrayList<int[]> validMoves = board.getValidMoves(fromRow, fromCol);

        for (int[] move : validMoves) {
            int row = move[0];
            int col = move[1];

            Circle highlightCircle = new Circle(SQUARE_SIZE / 6);
            highlightCircle.setFill(new Color(0, 0.8, 0, 0.5));
            highlightCircle.setMouseTransparent(true);
            highlightCircle.getStyleClass().add("move-highlight");

            squarePanes[row][col].getChildren().add(highlightCircle);
            highlightedMoves.add(new int[] { row, col });
        }
    }

    private void clearMoveHighlights() {
        for (int[] pos : highlightedMoves) {
            squarePanes[pos[0]][pos[1]].getChildren().removeIf(node -> node.getStyleClass().contains("move-highlight"));
        }
        highlightedMoves.clear();
    }

    private void refreshBoard() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                StackPane squarePane = squarePanes[row][col];
                squarePane.getChildren().removeIf(node -> node instanceof ImageView);

                Piece piece = board.getPiece(row, col);
                if (piece != null) {
                    ImageView pieceView = new ImageView(getPieceImage(piece));
                    pieceView.setFitWidth(SQUARE_SIZE * 0.8);
                    pieceView.setFitHeight(SQUARE_SIZE * 0.8);
                    pieceView.setPreserveRatio(true);
                    pieceView.setMouseTransparent(true);
                    squarePane.getChildren().add(pieceView);
                }
            }
        }
        clearMoveHighlights();
    }

    private void highlightSquare(int row, int col, boolean highlight) {
        if (highlight) {
            // Add a visual indicator without borders that might affect neighboring squares
            Rectangle highlightRect = new Rectangle(SQUARE_SIZE, SQUARE_SIZE);
            highlightRect.setFill(new Color(1, 1, 0, 0.3)); // Yellow transparent overlay
            highlightRect.setMouseTransparent(true);
            highlightRect.getStyleClass().add("selection-highlight");
            squarePanes[row][col].getChildren().add(0, highlightRect); // Add behind the piece
        } else {
            // Remove the highlight rectangle
            squarePanes[row][col].getChildren().removeIf(node -> node.getStyleClass().contains("selection-highlight"));
        }
    }

    private Image getPieceImage(Piece piece) {
        String typeName;
        switch (piece.getType()) {
            case PAWN:
                typeName = "Pion";
                break;
            case ROOK:
                typeName = "Tour";
                break;
            case KNIGHT:
                typeName = "Cavalier";
                break;
            case BISHOP:
                typeName = "Fou";
                break;
            case QUEEN:
                typeName = "Reine";
                break;
            case KING:
                typeName = "Roi";
                break;
            default:
                throw new IllegalArgumentException("Unknown piece type: " + piece.getType());
        }

        String colorName;
        switch (piece.getColor()) {
            case WHITE:
                colorName = (piece.getType() == Piece.PieceType.ROOK || piece.getType() == Piece.PieceType.QUEEN)
                        ? "Blanche"
                        : "Blanc";
                break;
            case BLACK:
                colorName = (piece.getType() == Piece.PieceType.ROOK || piece.getType() == Piece.PieceType.QUEEN)
                        ? "Noire"
                        : "Noir";
                break;
            default:
                throw new IllegalArgumentException("Unknown piece color: " + piece.getColor());
        }

        String path = "/" + typeName + " " + colorName + ".png";
        java.io.InputStream stream = getClass().getResourceAsStream(path);
        if (stream == null) {
            System.err.println("Cannot load image: " + path);
            throw new RuntimeException("Missing resource: " + path);
        }
        return new Image(stream);
    }

    public static void main(String[] args) {
        launch(args);
    }
}