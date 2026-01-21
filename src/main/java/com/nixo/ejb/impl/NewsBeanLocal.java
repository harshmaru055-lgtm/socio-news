package com.nixo.ejb.impl;

import com.nixo.entity.News;
import java.util.List;
import jakarta.ejb.Local;

@Local
public interface NewsBeanLocal {
    List<News> getAllNews();
    public News findById(Integer id);

}
