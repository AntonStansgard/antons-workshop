package se.gritacademy.antonsworkshop.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class GlobalErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {

        Object statusCode = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int code = statusCode != null ? Integer.parseInt(statusCode.toString()) : 0;

        model.addAttribute("code", code);

        switch (code) {

            case 400: return "error/403";
            case 401: return "error/401";
            case 403: return "error/403";
            case 404: return "error/404";
            case 500: return "error/500";

            default:
                return "error/default";
        }
    }
}
