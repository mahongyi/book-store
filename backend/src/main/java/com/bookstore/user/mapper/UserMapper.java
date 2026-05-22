package com.bookstore.user.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.bookstore.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.Optional;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    default Optional<User> findByUsername(String username) {
        return Optional.ofNullable(selectOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, username)));
    }

    default Optional<User> findByEmail(String email) {
        return Optional.ofNullable(selectOne(Wrappers.<User>lambdaQuery().eq(User::getEmail, email)));
    }

    default boolean existsByUsername(String username) {
        return selectCount(Wrappers.<User>lambdaQuery().eq(User::getUsername, username)) > 0;
    }

    default boolean existsByEmail(String email) {
        return selectCount(Wrappers.<User>lambdaQuery().eq(User::getEmail, email)) > 0;
    }
}
