package com.sky.service;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.Category;
import com.sky.entity.ShoppingCart;
import com.sky.result.PageResult;
import java.util.List;

public interface CategoryService {

    /**
     * 新增分类
     * @param categoryDTO
     */
    void save(CategoryDTO categoryDTO);

    /**
     * 分页查询
     * @param categoryPageQueryDTO
     * @return
     */
    PageResult pageQuery(CategoryPageQueryDTO categoryPageQueryDTO);

    /**
     * 根据id删除分类
     * @param id
     */
    void deleteById(Long id);

    /**
     * 修改分类
     * @param categoryDTO
     */
    void update(CategoryDTO categoryDTO);

    /**
     * 启用、禁用分类
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);

    /**
     * 根据类型查询分类
     * @param type
     * @return
     */
    List<Category> list(Integer type);

    interface AddressBookService {

        List<AddressBook> list(AddressBook addressBook);

        void save(AddressBook addressBook);

        AddressBook getById(Long id);

        void update(AddressBook addressBook);

        void setDefault(AddressBook addressBook);

        void deleteById(Long id);

    }

    interface ShoppingCartService {

        void addShoppingCart(ShoppingCartDTO shoppingCartDTO);  // 改成正确的拼写

        // 查看购物车
        List<ShoppingCart> showShoppingCart();
    }
}
