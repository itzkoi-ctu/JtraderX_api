package com.JTraderX.repository;

import com.JTraderX.domain.WithdrawStatus;
import com.JTraderX.model.User;
import com.JTraderX.model.Withdraw;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class WithdrawRepositoryImpl implements WithdrawRepositoryCustom {

    private final EntityManager em;

    @Override
    public Page<Withdraw> findAllWithFilters(String search, WithdrawStatus status, Pageable pageable) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Withdraw> cq = cb.createQuery(Withdraw.class);
        Root<Withdraw> root = cq.from(Withdraw.class);

        List<Predicate> predicates = new ArrayList<>();

        Join<Withdraw, User> userJoin = root.join("user", JoinType.LEFT);

        if (status != null) {
            predicates.add(cb.equal(root.get("status"), status));
        }

        if (search != null && !search.trim().isEmpty()) {
            String keyword = "%" + search.toLowerCase() + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(userJoin.get("email")), keyword),
                    cb.like(cb.lower(userJoin.get("fullName")), keyword)
            ));
        }

        cq.where(predicates.toArray(new Predicate[0]));
        cq.orderBy(cb.desc(root.get("createdAt")));

        TypedQuery<Withdraw> query = em.createQuery(cq);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        // Count query
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Withdraw> countRoot = countQuery.from(Withdraw.class);
        Join<Withdraw, User> countUserJoin = countRoot.join("user", JoinType.LEFT); // dùng alias khác

        List<Predicate> countPredicates = new ArrayList<>();

        if (status != null) {
            countPredicates.add(cb.equal(countRoot.get("status"), status));
        }

        if (search != null && !search.trim().isEmpty()) {
            String keyword = "%" + search.toLowerCase() + "%";
            countPredicates.add(cb.or(
                    cb.like(cb.lower(countUserJoin.get("email")), keyword),
                    cb.like(cb.lower(countUserJoin.get("fullName")), keyword)
            ));
        }

        countQuery.select(cb.count(countRoot)).where(countPredicates.toArray(new Predicate[0]));

        Long total = em.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(query.getResultList(), pageable, total);
    }

}

