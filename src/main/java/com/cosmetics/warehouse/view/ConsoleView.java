package com.cosmetics.warehouse.view;

import com.cosmetics.warehouse.controller.Controller;
import com.cosmetics.warehouse.controller.ControllerFactory;
import com.cosmetics.warehouse.controller.command.CommandResponseFormatter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Console-based implementation of {@link View}.
 * Adheres strictly to layered MVC rules: interacts with the rest of the application
 * exclusively through a single {@link Controller} instance.
 */
public final class ConsoleView implements View {
    private static final String PROMPT = "warehouse> ";

    private final Controller controller;
    private final InputStream inputStream;
    private final PrintStream outputStream;

    public ConsoleView() {
        this(ControllerFactory.getInstance().getController(), System.in, System.out);
    }

    public ConsoleView(Controller controller, InputStream inputStream, PrintStream outputStream) {
        this.controller = Objects.requireNonNull(controller, "Controller must not be null");
        this.inputStream = Objects.requireNonNull(inputStream, "InputStream must not be null");
        this.outputStream = Objects.requireNonNull(outputStream, "PrintStream must not be null");
    }

    @Override
    public void start() {
        printStartupHeader();

        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        try {
            while (true) {
                outputStream.print(PROMPT);
                outputStream.flush();

                String rawLine = reader.readLine();
                if (rawLine == null) {
                    outputStream.println();
                    outputStream.println(controller.executeTask("EXIT"));
                    break;
                }

                String trimmed = rawLine.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                if (isExitCommand(trimmed)) {
                    outputStream.println(controller.executeTask("EXIT"));
                    break;
                }

                String fullRequest = promptMissingParametersIfNeeded(trimmed, reader);
                if (fullRequest == null) {
                    outputStream.println();
                    outputStream.println(controller.executeTask("EXIT"));
                    break;
                }

                String response = controller.executeTask(fullRequest);
                outputStream.println(response);
                outputStream.println();
            }
        } catch (IOException e) {
            outputStream.println("ERROR: Console input stream failed: " + e.getMessage());
        }
    }

    private void printStartupHeader() {
        outputStream.println(controller.executeTask("INFO"));
        outputStream.println(controller.executeTask("HELP"));
        outputStream.println();
    }

    private static boolean isExitCommand(String request) {
        int spaceIdx = CommandResponseFormatter.indexOfWhitespace(request);
        String cmd = (spaceIdx >= 0 ? request.substring(0, spaceIdx) : request).trim().toUpperCase();
        return cmd.equals("EXIT") || cmd.equals("QUIT");
    }

    private String promptMissingParametersIfNeeded(String request, BufferedReader reader) throws IOException {
        if (CommandResponseFormatter.indexOfWhitespace(request) >= 0) {
            return request;
        }
        String upper = request.toUpperCase();
        String parameterPrompt = switch (upper) {
            case "SORT" -> "  Enter sort order (e.g., PRICE_ASC, PRICE_DESC, NAME_ASC, QUANTITY_DESC, BRAND_ASC): ";
            case "FIND_BY_ID", "FIND_ID" -> "  Enter product ID (e.g., SK-001): ";
            case "FIND_BY_CATEGORY", "FIND_CATEGORY", "CATEGORY" ->
                    "  Enter category (SKINCARE, MAKEUP, FRAGRANCE, HAIRCARE): ";
            case "SEARCH" ->
                    "  Enter search parameters as key=value pairs (e.g., category=SKINCARE minPrice=10 maxPrice=30): ";
            default -> null;
        };

        if (parameterPrompt == null) {
            return request;
        }

        outputStream.print(parameterPrompt);
        outputStream.flush();
        String paramLine = reader.readLine();
        if (paramLine == null) {
            return null;
        }
        String cleanParams = paramLine.trim();
        return cleanParams.isEmpty() ? upper : upper + " " + cleanParams;
    }
}
