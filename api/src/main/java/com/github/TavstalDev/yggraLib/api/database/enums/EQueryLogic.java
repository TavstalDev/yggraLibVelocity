package com.github.TavstalDev.yggraLib.api.database.enums;

import lombok.Getter;

/**
 * Logical operators used to combine conditions in a database query.
 */
@Getter
public enum EQueryLogic {
    /** Combines conditions that must all hold ({@code AND}). */
    AND("AND"),
    /** Combines conditions where at least one must hold ({@code OR}). */
    OR("OR");

    /**
     * The SQL text for this logical operator.
     */
    private final String sqlLogic;

    EQueryLogic(String sqlLogic) {
        this.sqlLogic = sqlLogic;
    }
}
