package org.lab4.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.lab4.dao.PointList;
import org.lab4.entity.Point;
import org.lab4.exceptions.ValidationException;
import org.lab4.service.PointService;
import org.lab4.service.ValidationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
public class MainController {

    private final PointList pointList;
    private final PointService pointService;
    private final ValidationService validationService;

    public MainController(PointList pointList, PointService pointService, ValidationService validationService) {
        this.pointList = pointList;
        this.pointService = pointService;
        this.validationService = validationService;
    }

    @GetMapping("/")
    public String index(Model model) {
        List<Point> points = new ArrayList<>(pointList.getPointList());
        Collections.reverse(points);
        model.addAttribute("points", points);
        return "index";
    }

    @GetMapping("/stats")
    public String stats(Model model) {
        model.addAttribute("total", pointList.getTotal());
        model.addAttribute("hits", pointList.getGoodCount());
        model.addAttribute("misses", pointList.getBadCount());
        model.addAttribute("lastClear", validationService.getFormattedTimestamp(pointList.getLastClear()));
        return "stats";
    }

    @PostMapping(value = "/clear")
    public String clear() {
        pointService.clear();
        return "redirect:/stats";
    }

    @PostMapping("/checkArea")
    public String checkArea(HttpServletRequest request, RedirectAttributes redirectAttributes){
        List<Point> pointsToCheck = (List<Point>)request.getAttribute("pointsToCheck");
        pointService.checkPoints(pointsToCheck, (Instant)request.getAttribute("start"));
        redirectAttributes.addFlashAttribute("pointsToCheck", pointsToCheck);
        return "redirect:/";
    }

    @PostMapping("/checkAreaClick")
    public String checkAreaClick(@RequestParam(value = "x", defaultValue = "") String x,
                                 @RequestParam(value = "y", defaultValue = "") String y,
                                 @RequestParam(value = "r", defaultValue = "") List<String> rs,
                                 RedirectAttributes redirectAttributes, HttpServletRequest request) {
        Instant start = Instant.now();
        double x_new = Double.parseDouble(x);
        double y_new = Double.parseDouble(y);
        List<Point> pointsToCheck = new ArrayList<>();
        for (String r : rs) {
            pointsToCheck.add(new Point(x_new, y_new, Double.parseDouble(r)));
        }
        pointService.checkPoints(pointsToCheck, start);
        redirectAttributes.addFlashAttribute("pointsToCheck", pointsToCheck);
        return "redirect:/";
    }

    @PostMapping("/")
    public String check(@RequestParam(name = "x", defaultValue = "") String x,
                        @RequestParam(name = "y", defaultValue = "") String y,
                        @RequestParam(name = "r", defaultValue = "") List<String> rs,
                        HttpServletRequest request, RedirectAttributes redirect) {
        request.setAttribute("start", Instant.now());
        request.setAttribute("pointsToCheck", null);
        try {
            List<Point> goodParams = validationService.validateParams(x, y, rs);
            request.setAttribute("pointsToCheck", goodParams);
            return "forward:/checkArea";
        } catch (ValidationException e) {
            List<String> errors = e.getErrors();
            redirect.addFlashAttribute("xError", errors.get(0));
            redirect.addFlashAttribute("yError", errors.get(1));
            redirect.addFlashAttribute("rError", errors.get(2));
            return "redirect:/";
        }
    }
}