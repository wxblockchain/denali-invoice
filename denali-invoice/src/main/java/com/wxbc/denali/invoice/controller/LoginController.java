package com.wxbc.denali.invoice.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * @author xiangchaolei
 */
@Controller
public class LoginController {
	
	@RequestMapping(value = "/index", method = RequestMethod.GET)
	public String index(Model model) {
		model.addAttribute("pageTitle","Index");
		return "index";
	}
	
	@RequestMapping(value = {"/login", "/logout"}, method= RequestMethod.GET)
	public String login(Model model) {
        model.addAttribute("pageTitle","Login");
		return "login";
	}
}