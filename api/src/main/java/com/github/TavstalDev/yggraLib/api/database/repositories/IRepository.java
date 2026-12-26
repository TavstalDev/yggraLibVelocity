package com.github.TavstalDev.yggraLib.api.database.repositories;

import com.github.TavstalDev.yggraLib.api.database.QueryCondition;
import com.github.TavstalDev.yggraLib.api.database.QueryCriteriaGroup;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Basic CRUD operations for a database repository.
 *
 * @param <ID> the entity ID type
 * @param <T>  the entity type
 */
@SuppressWarnings("unused")
public interface IRepository<ID, T> {

    /**
     * Returns the database table name used by this repository.
     *
     * @return the table name
     */
    String getTableName();

    /**
     * Makes sure the table exists and matches the expected schema.
     */
    void checkSchema();

    /**
     * Adds a new entity to the database.
     *
     * @param entity the entity to add
     * @return {@code true} if the insert worked, otherwise {@code false}
     */
    boolean add(T entity);

    /**
     * Finds an entity by its ID.
     *
     * @param id the entity ID
     * @return the entity, or {@code null} if it was not found
     */
    @Nullable T findById(ID id);

    /**
     * Finds entities that match the given conditions.
     *
     * @param cacheKey   optional cache key; use {@code null} to skip caching
     * @param conditions the conditions to filter by
     * @return a list of matching entities, or {@code null} if the query failed
     */
    @Nullable List<T> findByCriteria(@Nullable String cacheKey, QueryCondition... conditions);

    /**
     * Finds entities that match the given criteria groups.
     * Conditions within a group are combined using that group's logic,
     * while the groups themselves are combined with {@code OR}.
     *
     * @param cacheKey   optional cache key; use {@code null} to skip caching
     * @param conditions the criteria groups to filter by
     * @return a list of matching entities, or {@code null} if the query failed
     */
    @Nullable List<T> findByCriteria(@Nullable String cacheKey, QueryCriteriaGroup... conditions);

    /**
     * Returns all entities from this repository.
     *
     * @return a list of all entities, or {@code null} if the query failed
     */
    @Nullable List<T> findAll();

    /**
     * Updates an existing entity in the database.
     *
     * @param id     the ID of the entity to update
     * @param entity the entity with the new data
     * @return {@code true} if the update worked, otherwise {@code false}
     */
    boolean update(ID id, T entity);

    /**
     * Deletes an entity from the database.
     *
     * @param entity the entity to delete
     * @return {@code true} if the delete worked, otherwise {@code false}
     */
    boolean delete(T entity);

    /**
     * Deletes an entity by its ID.
     *
     * @param id the ID of the entity to delete
     * @return {@code true} if the delete worked, otherwise {@code false}
     */
    boolean deleteById(ID id);

    /**
     * Deletes entities that match the given conditions.
     *
     * @param conditions the conditions to filter by
     * @return {@code true} if the delete worked, otherwise {@code false}
     */
    @SuppressWarnings("UnusedReturnValue")
    boolean deleteByCriteria(QueryCondition... conditions);

    /**
     * Deletes entities that match the given criteria groups.
     * Conditions within a group are combined using that group's logic,
     * while the groups themselves are combined with {@code OR}.
     *
     * @param conditions the criteria groups to filter by
     * @return {@code true} if the delete worked, otherwise {@code false}
     */
    @SuppressWarnings("UnusedReturnValue")
    boolean deleteByCriteria(QueryCriteriaGroup... conditions);

    /**
     * Checks whether an entity with the given ID exists.
     *
     * @param id the ID to check
     * @return {@code true} if the entity exists, otherwise {@code false}
     */
    boolean existsById(ID id);

    /**
     * Returns the number of entities in the table.
     *
     * @return the entity count
     */
    long count();
}
