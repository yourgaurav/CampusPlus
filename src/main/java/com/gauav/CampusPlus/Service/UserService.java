package com.gauav.CampusPlus.Service;

import com.gauav.CampusPlus.dto.UserRequest;
import com.gauav.CampusPlus.dto.UserResponse;
import com.gauav.CampusPlus.dto.UserUpdateRequest;
import com.gauav.CampusPlus.entity.Department;
import com.gauav.CampusPlus.entity.User;
import com.gauav.CampusPlus.exception.DepartmentNotFoundException;
import com.gauav.CampusPlus.exception.DuplicateUserException;
import com.gauav.CampusPlus.exception.UserNotFoundException;
import com.gauav.CampusPlus.repository.DepartmentRepository;
import com.gauav.CampusPlus.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, DepartmentRepository departmentRepository,PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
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

        user.setPassword(
                passwordEncoder.encode(userRequest.getPassword())
        );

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

    public UserResponse getUserById(Long id){

        User user = userRepository.findById(id)
                     .orElseThrow(() -> new UserNotFoundException(  "User not found with ID: " + id));

        return userToUserResponse(user);
    }

    @Transactional
    public UserResponse updateUser(Long id , UserUpdateRequest userRequest){

        // 1. find existing user

        User user = userRepository.findById(id)
                      .orElseThrow(() -> new  UserNotFoundException(  "User not found with ID: " + id));


        // 2. Check Duplicate email (excluding this user)

        if(userRepository.existsByEmailAndIdNot(
                userRequest.getEmail(),id
        )){
            throw new DuplicateUserException("Email already exists" + userRequest.getEmail());
        }

        // 3. Find Department

        Department department = findDepartmentById(userRequest.getDepartmentId());


        // 4.Update existing user fields
        user.setName(userRequest.getName());
        user.setDepartment(department);
        user.setRole(userRequest.getRole());
        user.setEmail(userRequest.getEmail());

        // 5.saved and return DTO
        User updatedUser = userRepository.save(user);

        return userToUserResponse(updatedUser);

    }


    @Transactional
    public void deleteUser(Long id){

        User user = userRepository.findById(id)
                      .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        userRepository.delete(user);
    }

    public Page<UserResponse> getAllUsers(Pageable pageable){
       Page<User> users = userRepository.findAll(pageable);

       return users.map(this::userToUserResponse);
    }

}
