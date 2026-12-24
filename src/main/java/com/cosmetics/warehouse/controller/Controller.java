package com.cosmetics.warehouse.controller;

/**
 * Controller layer interface for receiving client requests and returning formatted responses.
 */
public interface Controller {

    /**
     * Parses and executes a client request string and returns a formatted response.
     *
     * @param request raw command request string (e.g., {@code "FIND_BY_ID SK-001"})
     * @return formatted text response for the view layer
     */
    String executeTask(String request);
}
