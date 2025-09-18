package com.meratodo.auth_service.utils;

import com.meratodo.auth_service.enums.TeamRole;
import org.springframework.security.core.Authentication;

public interface PermissionCheck {
    boolean isAdmin(Authentication auth);
    boolean isTeamOwner(Long teamId, Long userId);
    boolean isTeamMember(Long teamId, Long userId);
    boolean hasTeamRole(Long teamId, Long userId, TeamRole requiredRole);

    boolean isProjectOwner(Long projectId, Long userId);
    boolean isProjectMember(Long projectId, Long userId);
    boolean hasProjectRole(Long projectId, Long userId, TeamRole requiredRole);

    boolean isTaskAssignee(Long taskId, Long userId);
    boolean canAccessTask(Long taskId, Long userId, boolean forEdit);
}
