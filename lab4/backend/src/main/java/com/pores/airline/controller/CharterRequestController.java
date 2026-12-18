package com.pores.airline.controller;

import com.pores.airline.security.UserPrincipal;
import com.pores.airline.service.CharterRequestService;
import com.pores.airline.view.CharterRequestCreate;
import com.pores.airline.view.CharterRequestView;
import com.pores.airline.view.CharterStatusUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/charters")
public class CharterRequestController {

    private final CharterRequestService charterRequestService;

    public CharterRequestController(CharterRequestService charterRequestService) {
        this.charterRequestService = charterRequestService;
    }

    @GetMapping
    public List<CharterRequestView> findAll() {
        return charterRequestService.findAll().stream()
                .map(CharterRequestView::from)
                .toList();
    }

    @GetMapping("/my")
    public List<CharterRequestView> findMine(@AuthenticationPrincipal UserPrincipal principal) {
        return charterRequestService.findByUserId(principal.getId()).stream()
                .map(CharterRequestView::from)
                .toList();
    }

    @GetMapping("/{id}")
    public CharterRequestView findById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return CharterRequestView.from(
                charterRequestService.findByIdForUser(id, principal.getId(), principal.isAdmin())
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CharterRequestView create(
            @Valid @RequestBody CharterRequestCreate request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return CharterRequestView.from(charterRequestService.create(principal.getId(), request));
    }

    @PostMapping("/{id}/cancel")
    public CharterRequestView cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return CharterRequestView.from(
                charterRequestService.cancelByUser(id, principal.getId(), principal.isAdmin())
        );
    }

    @PatchMapping("/{id}/status")
    public CharterRequestView updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody CharterStatusUpdateRequest request
    ) {
        return CharterRequestView.from(charterRequestService.updateStatusByAdmin(id, request.status()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        charterRequestService.delete(id);
    }
}
