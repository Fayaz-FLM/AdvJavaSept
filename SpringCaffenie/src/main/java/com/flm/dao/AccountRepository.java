package com.flm.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.flm.model.Account;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long>{

}
