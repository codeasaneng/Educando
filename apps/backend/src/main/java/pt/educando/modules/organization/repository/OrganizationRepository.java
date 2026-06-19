package pt.educando.modules.organization.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.educando.modules.organization.model.Organization;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositório JPA para organizações.
 *
 * <p>Opera sempre no schema {@code public} — dados globais da plataforma.</p>
 */
@Repository
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

    Optional<Organization> findBySlug(String slug);

    boolean existsBySlug(String slug);

    boolean existsByEmail(String email);

    Page<Organization> findByStatus(Organization.OrganizationStatus status, Pageable pageable);

    @Query("SELECT o FROM Organization o WHERE " +
           "LOWER(o.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(o.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(o.slug) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Organization> search(@Param("search") String search, Pageable pageable);

    long countByStatus(Organization.OrganizationStatus status);
}
