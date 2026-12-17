package vti.dtn.authservice.common.request;

import jakarta.validation.constraints.NotEmpty;
import vti.dtn.authservice.common.Role;

import java.util.Set;

public record ChangeRolesRequest(@NotEmpty Set<Role> roles) {

}
