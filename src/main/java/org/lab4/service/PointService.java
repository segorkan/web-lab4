package org.lab4.service;

import org.lab4.dao.PointList;
import org.lab4.entity.Point;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.List;

@Service
public class PointService {

    private final ValidationService validationService;
    private final PointList pointList;

    public PointService(ValidationService validationService, PointList pointList) {
        this.validationService = validationService;
        this.pointList = pointList;
    }

    public void checkPoints(List<Point> points, Instant start) {
        for (Point point : points) {
            boolean hit = validationService.checkIfInsideFigure(point.getX(), point.getY(), point.getR());
            point.setResult(hit);
            point.setExecTime(start);
            pointList.addPoint(point);
        }
    }

    public void clear(){
        pointList.setLastClear(Instant.now());
        pointList.clearPoints();
    }
}