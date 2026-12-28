package pl.stepczynski.payflow.web;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.stepczynski.payflow.notification.NotificationService;
import pl.stepczynski.payflow.notification.dto.NotificationDto;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping()
    public ResponseEntity<Page<NotificationDto>> getNotifications(@AuthenticationPrincipal Jwt jwt,
                                                                  @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
                                                                  Pageable pageable) {
    Long userId = Long.valueOf(jwt.getSubject());
    return ResponseEntity.ok(notificationService.getNotifications(userId, pageable));
    }
}
