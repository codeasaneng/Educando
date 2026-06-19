package pt.educando.modules.organization.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pt.educando.modules.organization.dto.CreateOrganizationRequest;
import pt.educando.modules.organization.dto.OrganizationResponse;
import pt.educando.modules.organization.service.OrganizationService;

import java.util.UUID;

/**
 * REST Controller para gestão de organizações.
 *
 * <p>Endpoints públicos para Super Admins e criação de novas organizações.</p>
 */
@RestController
@RequestMapping("/organizations")
@RequiredArgsConstructor
@Tag(name = "Organizations", description = "Gestão de organizações (tenants)")
public class OrganizationController {

    private final OrganizationService organizationService;

    @PostMapping
    @Operation(summary = "Criar nova organização")
    public ResponseEntity<OrganizationResponse> create(
            @Valid @RequestBody CreateOrganizationRequest request) {
        OrganizationResponse response = organizationService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar organização por ID")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ORG_ADMIN')")
    public ResponseEntity<OrganizationResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(organizationService.findById(id));
    }

    @GetMapping("/slug/{slug}")
    @Operation(summary = "Buscar organização pelo slug")
    public ResponseEntity<OrganizationResponse> findBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(organizationService.findBySlug(slug));
    }

    @GetMapping
    @Operation(summary = "Listar todas as organizações (Super Admin)")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Page<OrganizationResponse>> findAll(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(organizationService.findAll(search, pageable));
    }
}
