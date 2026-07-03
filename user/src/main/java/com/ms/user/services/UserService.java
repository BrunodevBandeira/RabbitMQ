package com.ms.user.services;

import com.ms.user.model.UserModel;
import com.ms.user.producers.UserProducer;
import com.ms.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service

public class UserService {

    final UserRepository userRepository;
    final UserProducer userProducer;

    public UserService(UserRepository userRepository, UserProducer userProducer) {
        this.userRepository = userRepository;
        this.userProducer = userProducer;
    }

    @Transactional
    public UserModel save(UserModel userModel){
        userModel = userRepository.save(userModel);
        userProducer.publishMessageEmail(userModel);
        return userModel;
    }


    @Transactional
    public UserModel saveDirect(UserModel userModel) {
        userModel = userRepository.save(userModel);
        userProducer.publishMsgEmailDirect(userModel);
        return userModel;
    }


    @Transactional
    public UserModel saveTopic(UserModel userModel) {
        userModel = userRepository.save(userModel);
        userProducer.publishMsgEmailTopic(userModel);
        return userModel;
    }


    @Transactional
    public UserModel saveHeaders(UserModel userModel) {
        userModel = userRepository.save(userModel);
        userProducer.publishMsgEmailHeaders(userModel);
        return userModel;
    }

    @Transactional
    public UserModel saveFanout(UserModel userModel) {
        userModel = userRepository.save(userModel);
        userProducer.publishMsgEmailFanout(userModel);
        return userModel;
    }
}





















