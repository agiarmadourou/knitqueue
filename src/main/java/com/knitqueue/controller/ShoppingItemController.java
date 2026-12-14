package com.knitqueue.controller;


import com.knitqueue.service.AppUserService;
import com.knitqueue.service.ProjectService;
import com.knitqueue.service.ShoppingItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ShoppingItemController {
    private final ShoppingItemService shoppingItemService;
    private final ProjectService projectService;
    private final AppUserService appUserService;

    public ShoppingItemController(ShoppingItemService shoppingItemService,
                                  ProjectService projectService,
                                  AppUserService appUserService) {
        this.shoppingItemService = shoppingItemService;
        this.projectService = projectService;
        this.appUserService = appUserService;
    }





}
