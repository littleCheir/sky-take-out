package com.sky.mapper;

import com.sky.entity.DailyUser;
import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper {

    /**
     * 根据openid获取用户
     * @param openid
     * @return
     */
    @Select("select * from sky_take_out.user where openid = #{openid}")
    User getByOpenid(String openid);

    /**
     * 插入用户数据
     * @param user
     */
    void insert(User user);

    /**
     * 根据id查询用户
     * @param id
     * @return
     */
    @Select("select * from sky_take_out.user where id = #{id}")
    User getById(Long id);

    /**
     * 根据创建时间条件查询新增用户
     * @param map
     * @return
     */
    List<DailyUser> getAddUserByDate(Map<String, Object> map);

    /**
     * 根据创建时间查询总用户
     * @param localDateTime
     * @return
     */
    @Select("select count(id) from sky_take_out.user where create_time <= #{localDateTime}")
    Integer getTotalUserByCreateTime(LocalDateTime localDateTime);
}
