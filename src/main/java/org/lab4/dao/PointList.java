package org.lab4.dao;

import org.lab4.entity.Point;
import org.springframework.stereotype.Repository;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Repository
public class PointList implements Serializable {
    private List<Point> pointList;
    Instant lastClear;

    public PointList() {
        this.pointList = new ArrayList<>();
    }

    public PointList(List<Point> pointList) {
        this.pointList = pointList;
    }

    public void addPoint(Point point){
        this.pointList.add(point);
    }

    public List<Point> getPointList() {
        return pointList;
    }

    public void setPointList(List<Point> pointList) {
        this.pointList = pointList;
    }

    public int getTotal(){
        return pointList.size();
    }

    public int getGoodCount() {
        return (int)pointList.stream().filter(point -> point.isResult()).count();
    }

    public int getBadCount(){
        return pointList.size() - getGoodCount();
    }

    public Instant getLastClear(){
        return this.lastClear;
    }

    public void setLastClear(Instant lastClear){
        this.lastClear = lastClear;
    }

    public void clearPoints(){
        this.pointList.clear();
    }
}
