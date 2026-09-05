package com.project.urlshortener.repository;

import com.project.urlshortener.entity.Url;
import com.project.urlshortener.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<Url, Long> {
    Optional<Url> findByShortCode(String shortCode);
    @Query(value = "SELECT nextval('url_id_seq')", nativeQuery = true)
    Long getNextId();

    Optional<Url> findByoriginalUrl(String originalUrl);

    Optional<Url> findByUserAndOriginalUrl(User user, String originalUrl);

    List<Url> findByUser(User user);
}
