package com.nixo.jsf;

import com.nixo.entity.News;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@Named
@ViewScoped
public class AdminReportedNewsBean implements Serializable {

    @PersistenceContext
    private EntityManager em;

    private List<ReportedNewsDTO> reportedNews;

    @PostConstruct
    public void init() {

        List<Object[]> rows = em.createQuery(
                "SELECT n, COUNT(r) "
                + "FROM News n JOIN NewsReport r ON r.news = n "
                + "GROUP BY n "
                + "ORDER BY COUNT(r) DESC",
                Object[].class
        ).getResultList();

        reportedNews = new ArrayList<>();

        for (Object[] row : rows) {
            reportedNews.add(
                    new ReportedNewsDTO(
                            (News) row[0],
                            ((Long) row[1]).intValue()
                    )
            );
        }
    }

    @Transactional
    public void deleteNews(Integer newsId) {
        News n = em.find(News.class, newsId);
        if (n != null) {
            em.remove(n);
        }
        init(); 
    }

    public List<ReportedNewsDTO> getReportedNews() {
        return reportedNews;
    }
}
