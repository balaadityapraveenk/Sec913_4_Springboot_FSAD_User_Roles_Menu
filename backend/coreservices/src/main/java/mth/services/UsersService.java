package mth.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mth.models.Users;
import mth.models.Roles;
import mth.models.Rolesmapping;
import mth.models.Menus;
import mth.repository.UsersRepository;
import mth.repository.RolesRepository;
import mth.repository.MenusRepository;
import mth.repository.RolesmappingRepository;
import jakarta.transaction.Transactional;
import jakarta.annotation.PostConstruct;

@Service
public class UsersService {
	
	@Autowired
	UsersRepository UR;
	
	@Autowired
	RolesRepository RR;
	
	@Autowired
	MenusRepository MR;
	
	@Autowired
	RolesmappingRepository RMR;
	
	@Autowired
	JwtService JWT;

	@PostConstruct
	public void init() {
		// Seed roles if empty
		if (RR.count() == 0) {
			Roles r1 = new Roles(); r1.setRole(1L); r1.setRolename("User"); RR.save(r1);
			Roles r2 = new Roles(); r2.setRole(2L); r2.setRolename("Manager"); RR.save(r2);
			Roles r3 = new Roles(); r3.setRole(3L); r3.setRolename("Admin"); RR.save(r3);
		}

		// Check if "Roles" menu exists
		List<Menus> menus = MR.findAll();
		Menus rolesMenu = menus.stream().filter(m -> "Roles".equals(m.getMenu())).findFirst().orElse(null);
		
		if (rolesMenu == null) {
			long nextId = menus.stream().mapToLong(Menus::getMid).max().orElse(0) + 1;
			rolesMenu = new Menus();
			rolesMenu.setMid(nextId);
			rolesMenu.setMenu("Roles");
			rolesMenu.setIcon("dashboard.png");
			MR.save(rolesMenu);
		}
			
		// Try to assign it to ALL roles to ensure the user can see it for testing
		List<Roles> allRoles = RR.findAll();
		for (Roles r : allRoles) {
			if (rolesMenu != null) {
				List<Object> rMenus = UR.getMenus(r.getRole());
				boolean isMapped = rMenus.stream().anyMatch(m -> {
					if (m instanceof Menus) {
						return "Roles".equals(((Menus) m).getMenu());
					} else if (m instanceof Object[]) {
					    Object[] arr = (Object[]) m;
					    return arr.length > 1 && "Roles".equals(arr[1]);
					}
					return false;
				});
				if (!isMapped) {
					Rolesmapping rm = new Rolesmapping();
					rm.setRole(r);
					rm.setMenu(rolesMenu);
					RMR.save(rm);
				}
			}
		}

		// Check if "User Manager" menu exists
		List<Menus> updatedMenus = MR.findAll();
		Menus usersMenu = updatedMenus.stream().filter(m -> "User Manager".equals(m.getMenu())).findFirst().orElse(null);
		
		if (usersMenu == null) {
			long nextId = updatedMenus.stream().mapToLong(Menus::getMid).max().orElse(0) + 1;
			usersMenu = new Menus();
			usersMenu.setMid(nextId);
			usersMenu.setMenu("User Manager");
			usersMenu.setIcon("dashboard.png");
			MR.save(usersMenu);
		}

		// Map to Admin role (Role 3L)
		if (usersMenu != null) {
			Roles adminRole = RR.findById(3L).orElse(null);
			if (adminRole != null) {
				List<Object> rMenus = UR.getMenus(adminRole.getRole());
				boolean isMapped = rMenus.stream().anyMatch(m -> {
					if (m instanceof Menus) {
						return "User Manager".equals(((Menus) m).getMenu());
					} else if (m instanceof Object[]) {
					    Object[] arr = (Object[]) m;
					    return arr.length > 1 && "User Manager".equals(arr[1]);
					}
					return false;
				});
				if (!isMapped) {
					Rolesmapping rm = new Rolesmapping();
					rm.setRole(adminRole);
					rm.setMenu(usersMenu);
					RMR.save(rm);
				}
			}
		}
	}
		
	public Object signup(Users U)
	{
		Map<String, Object> response = new HashMap<>();
		try
		{
			Object id = UR.checkByEmail(U.getEmail());
			if(id != null)
			{				
				response.put("code", 501);
				response.put("message", "Email ID already registered");
			}
			else
			{
				if (U.getRole() == 0) {
					U.setRole(1);		//Setting default role to the new user
				}
				U.setStatus(1);		//Make the status of the user as active
				
				UR.save(U);			//Insert into the database table (users)
				
				response.put("code", 200);
				response.put("message", "User account has been created.");
			}
		}catch(Exception e)
		{
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}
	
	public Object signin(Map<String, Object> data)
	{
		Map<String, Object> response = new HashMap<>();
		try
		{
			Object role = UR.validateCredentials(data.get("username").toString(), data.get("password").toString()); 	//Validate user name and password
			if(role != null)
			{
				response.put("code", 200);
				response.put("jwt", JWT.generateJWT(data.get("username"), role)); //Generate JWT token and return as response
			}
			else
			{
				response.put("code", 404);
				response.put("message", "Invalid Credentials!");
			}
		}catch(Exception e)
		{
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}
	
	public Object uinfo(String token)
	{
		Map<String, Object> response = new HashMap<>();
		try
		{
			Map<String, Object> payload = JWT.validateJWT(token);
	        String email = (String) payload.get("username");
	        Users U = (Users) UR.findByEmail(email);
	        
	        List<Object> menuList = UR.getMenus(Long.valueOf(U.getRole()));
			
	        response.put("code", 200);
	        response.put("fullname", U.getFullname());
	        response.put("role", U.getRole());
	        response.put("menulist", menuList);
		}catch(Exception e)
		{
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}
	
	public Object getRoles()
	{
		Map<String, Object> response = new HashMap<>();
		try
		{
			response.put("code", 200);
			response.put("data", RR.findAll());
		}catch(Exception e)
		{
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}

	public Object addRole(Roles role) {
		Map<String, Object> response = new HashMap<>();
		try {
			long nextId = RR.findAll().stream().mapToLong(Roles::getRole).max().orElse(0) + 1;
			role.setRole(nextId);
			RR.save(role);
			response.put("code", 200);
			response.put("message", "Role added successfully");
		} catch (Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}

	public Object updateRole(Roles role) {
		Map<String, Object> response = new HashMap<>();
		try {
			Roles r = RR.findById(role.getRole()).orElse(null);
			if (r != null) {
				r.setRolename(role.getRolename());
				RR.save(r);
				response.put("code", 200);
				response.put("message", "Role updated successfully");
			} else {
				response.put("code", 404);
				response.put("message", "Role not found");
			}
		} catch (Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}

	@Transactional
	public Object deleteRole(Long roleId) {
		Map<String, Object> response = new HashMap<>();
		try {
			RMR.deleteByRoleId(roleId);
			RR.deleteById(roleId);
			response.put("code", 200);
			response.put("message", "Role deleted successfully");
		} catch (Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}

	public Object getMenus() {
		Map<String, Object> response = new HashMap<>();
		try {
			response.put("code", 200);
			response.put("data", MR.findAll());
		} catch (Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}

	@Transactional
	public Object updateRoleMenus(Long roleId, List<Long> menuIds) {
		Map<String, Object> response = new HashMap<>();
		try {
			RMR.deleteByRoleId(roleId);
			Roles role = RR.findById(roleId).orElse(null);
			if(role != null) {
				for (Long mid : menuIds) {
					Menus menu = MR.findById(mid).orElse(null);
					if(menu != null) {
						Rolesmapping rm = new Rolesmapping();
						rm.setRole(role);
						rm.setMenu(menu);
						RMR.save(rm);
					}
				}
			}
			response.put("code", 200);
			response.put("message", "Role menus updated successfully");
		} catch (Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}

	public Object getRoleMenus(Long roleId) {
		Map<String, Object> response = new HashMap<>();
		try {
			List<Object> menuList = UR.getMenus(roleId);
			response.put("code", 200);
			response.put("data", menuList);
		} catch (Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}

	public Object addMenu(mth.models.Menus menuObj) {
		java.util.Map<String, Object> response = new java.util.HashMap<>();
		try {
			long nextId = MR.findAll().stream().mapToLong(mth.models.Menus::getMid).max().orElse(0) + 1;
			menuObj.setMid(nextId);
			if (menuObj.getIcon() == null) {
				menuObj.setIcon("dashboard.png");
			}
			MR.save(menuObj);
			response.put("code", 200);
			response.put("message", "Menu added successfully");
		} catch (Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}

	public Object listUsers() {
		Map<String, Object> response = new HashMap<>();
		try {
			response.put("code", 200);
			response.put("data", UR.findAll());
		} catch (Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
		}
		return response;
	}
}
