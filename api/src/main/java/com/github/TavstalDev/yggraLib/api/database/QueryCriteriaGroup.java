package com.github.TavstalDev.yggraLib.api.database;

import com.github.TavstalDev.yggraLib.api.database.enums.EQueryLogic;
import com.github.TavstalDev.yggraLib.api.utils.ListUtil;
import lombok.Getter;

import java.util.List;

/**
 * Represents a group of query conditions combined with a single logical operator.
 */
@Getter
public class QueryCriteriaGroup {
    /** The logic used to combine the conditions in this group. */
    private final EQueryLogic logic;
    /** The conditions belonging to this group. */
    private final List<QueryCondition> conditions;

    /**
     * Creates a new criteria group.
     *
     * @param logic      the logic used to combine the conditions
     * @param conditions the conditions in this group
     */
    public QueryCriteriaGroup(EQueryLogic logic, List<QueryCondition> conditions) {
        this.logic = logic;
        this.conditions = conditions;
    }

    /**
     * Creates a group that combines the given nodes with {@code AND}.
     *
     * @param nodes the criteria nodes to combine
     * @return a group requiring all of the nodes to match
     */
    public static QueryCriteriaGroup and(QueryCondition... nodes) {
        return new QueryCriteriaGroup(EQueryLogic.AND, ListUtil.of(nodes));
    }

    /**
     * Creates a group that combines the given nodes with {@code OR}.
     *
     * @param nodes the criteria nodes to combine
     * @return a group requiring at least one of the nodes to match
     */
    public static QueryCriteriaGroup or(QueryCondition... nodes) {
        return new QueryCriteriaGroup(EQueryLogic.OR, ListUtil.of(nodes));
    }
}
