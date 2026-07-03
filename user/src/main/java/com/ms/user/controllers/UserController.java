package com.ms.user.controllers;


import com.ms.user.dtos.UserRecordDto;
import com.ms.user.model.UserModel;
import com.ms.user.services.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/default")
    public ResponseEntity<UserModel> saveUser(@RequestBody @Valid UserRecordDto userRecordDto) {
        try {
            UserModel userModel = new UserModel();
            BeanUtils.copyProperties(userRecordDto, userModel);
            return ResponseEntity.status(HttpStatus.CREATED).body(userService.save(userModel));
        } catch(Exception e) {
            logger.error("Falha no controller do DEFAULT", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }


    @PostMapping("/direct")
    public ResponseEntity<UserModel> saveUserDirect(@RequestBody @Valid UserRecordDto userRecordDto) {
        try {
            UserModel userModel = new UserModel();
            BeanUtils.copyProperties(userRecordDto, userModel);
            return ResponseEntity.status(HttpStatus.CREATED).body(userService.saveDirect(userModel));
        } catch (Exception e) {
            logger.error("Falha no controller do DIRECT", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @PostMapping("/topic")
    public ResponseEntity<UserModel> saveUserTopic(@RequestBody @Valid UserRecordDto userRecordDto) {
        try {
            UserModel userModel = new UserModel();
            BeanUtils.copyProperties(userRecordDto, userModel);
            return ResponseEntity.status(HttpStatus.CREATED).body(userService.saveTopic(userModel));
        } catch (Exception e) {
            logger.error("Falha no controller do TOPIC", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    @PostMapping("/fanout")
    public ResponseEntity<UserModel> saveUserFanout(@RequestBody @Valid UserRecordDto userRecordDto) {
        try {
            UserModel userModel = new UserModel();
            BeanUtils.copyProperties(userRecordDto, userModel);
            return ResponseEntity.status(HttpStatus.CREATED).body(userService.saveFanout(userModel));
        } catch (Exception e) {
            logger.error("Falha no controller do FANOUT", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }


    @PostMapping("/headers")
    public ResponseEntity<UserModel> saveUserHeaders(@RequestBody @Valid UserRecordDto userRecordDto) {
        try {
            UserModel userModel = new UserModel();
            BeanUtils.copyProperties(userRecordDto, userModel);
            return ResponseEntity.status(HttpStatus.CREATED).body(userService.saveHeaders(userModel));
        } catch (Exception e) {
            logger.error("Falha no controller do HEADERS", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }


}
