package simpleSecurity.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;
import simpleSecurity.dto.dto.RoleResponse;
import simpleSecurity.dto.request.RoleRequest;
import simpleSecurity.service.RoleService;

import java.util.List;

@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class RoleController {
    RoleService roleService;

    @PostMapping
    public RoleResponse create(@RequestBody RoleRequest request){
        return roleService.create(request);
    }

    @GetMapping
    public List<RoleResponse> getAll(){
        return roleService.getAll();
    }

    @PutMapping("/{roleName}")
    public RoleResponse update(@PathVariable String roleName, @RequestBody RoleRequest request){
        return roleService.update(roleName,request);
    }
}
