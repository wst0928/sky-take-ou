package com.sky.service;

import com.sky.dto.DishDTO;

public interface DishSercive {

    //新增菜品和对应的口味

    public void saveWithFlavor(DishDTO dishDTO);

}
