package com.nixo.jsf;

import com.nixo.entity.News;
import java.io.Serializable;

public class ReportedNewsDTO implements Serializable {

    private News news;
    private int reportCount;

    public ReportedNewsDTO(News news, int reportCount) {
        this.news = news;
        this.reportCount = reportCount;
    }

    public News getNews() {
        return news;
    }

    public int getReportCount() {
        return reportCount;
    }
}
