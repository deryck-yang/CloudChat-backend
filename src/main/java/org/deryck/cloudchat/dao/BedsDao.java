package org.deryck.cloudchat.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.deryck.cloudchat.entity.Bed;

import java.util.List;
import java.util.Set;

@Mapper
public interface BedsDao {

    @Select("select id,isEmpty,posX,posY,playerOpenId from beds;")
    List<Bed> getAll();

    @Update("update beds set playerOpenId = #{playerOpenId},isEmpty = 0 where id = #{bedId}")
    boolean setBedNoEmpty(@Param("bedId")Integer bedId,@Param("playerOpenId")String playerOpenId);

    @Update("update beds set isEmpty = 1 where id = #{bedId}")
    boolean setBedEmpty(@Param("bedId")Integer bedId);
}
