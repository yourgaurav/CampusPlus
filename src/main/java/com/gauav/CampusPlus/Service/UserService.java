package com.gauav.CampusPlus.Service;

import com.gauav.CampusPlus.dto.UserRequest;
import com.gauav.CampusPlus.dto.UserResponse;
import com.gauav.CampusPlus.entity.Department;
import com.gauav.CampusPlus.entity.User;
import com.gauav.CampusPlus.exception.DepartmentNotFoundException;
import com.gauav.CampusPlus.exception.DuplicateUserException;
import com.gauav.CampusPlus.repository.DepartmentRepository;
import com.gauav.CampusPlus.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    public UserService(UserRepository userRepository, DepartmentRepository departmentRepository) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
    }

    public void checkEmailAvailability(String email){

        if(userRepository.existsByEmail(email)){
            throw new DuplicateUserException("Email already exists" + email);
        }

    }

    // get department getDepartmentById

    public Department findDepartmentById(Long departmentId){
        return departmentRepository.findById(departmentId)
                .orElseThrow(()-> new DepartmentNotFoundException("department not found" +  departmentId));
    }

    // registration request

    public UserResponse registerUser(UserRequest userRequest){

        checkEmailAvailability(userRequest.getEmail());
        Department department= findDepartmentById(userRequest.getDepartmentId());

        User user = new User();
        user.setEmail(userRequest.getEmail());
        user.setName(userRequest.getName());
        user.setDepartment(department);
        user.setRole(userRequest.getRole());

        User savedUser = userRepository.save(user);
        return userToUserResponse(savedUser);


    }

    private UserResponse userToUserResponse(User user){

        UserResponse response = new UserResponse();

        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setName(user.getName());
        response.setRole(user.getRole());
        response.setDepartmentId(user.getDepartment().getId());
        response.setDepartmentName(user.getDepartment().getName());

        return response;
    }

    public List<UserResponse> getAllUsers(){
        List<User> users = userRepository.findAll();

        return users.stream()
                .map(this::userToUserResponse)
                .toList();
    }

}
