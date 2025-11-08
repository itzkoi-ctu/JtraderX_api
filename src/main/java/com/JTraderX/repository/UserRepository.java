package com.JTraderX.repository;


import com.JTraderX.domain.AccountStatus;
import com.JTraderX.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String>  {
    User findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("""
        SELECT u FROM User u
        WHERE 
            (:search IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
             OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))
             OR LOWER(u.phoneNumber) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:accountStatus IS NULL OR u.accountStatus = :accountStatus)
    """)
    Page<User> findAllWithFilters(@Param("search") String search,
                                  @Param("accountStatus") AccountStatus accountStatus,
                                  Pageable pageable);

}
    


