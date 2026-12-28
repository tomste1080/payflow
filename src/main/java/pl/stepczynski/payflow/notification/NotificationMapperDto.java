package pl.stepczynski.payflow.notification;

import pl.stepczynski.payflow.notification.dto.NotificationDto;

public class NotificationMapperDto {
    static NotificationDto toDto(Notification notification) {
        NotificationDto notificationDto = new NotificationDto();
        notificationDto.setId(notification.getId());
        notificationDto.setMessage(notification.getMessage());
        notificationDto.setRead(notification.isRead());
        notificationDto.setCreatedAt(notification.getCreatedAt());
        return notificationDto;
    }
}
