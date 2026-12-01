/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.electronicstore.service.impl;

import com.mycompany.electronicstore.model.Accesorie;
import com.mycompany.electronicstore.repository.AccesorieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.mycompany.electronicstore.service.AccesorieService;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.ai.tool.annotation.Tool;
/**
 *
 * @author dmytr
 */
@Service
public class AccesorieServiceImpl implements AccesorieService{
    
    private final AccesorieRepository accRepo;

    @Autowired
    public AccesorieServiceImpl(AccesorieRepository accRepo) {
        this.accRepo = accRepo;
    }

    public String getByCriterias(double minPrice,double maxPrice,String brand,String[] name){
        List<Accesorie> acc=accRepo.findByPrice(minPrice, maxPrice);
        acc=sortByBrand(acc,brand);
        acc=sortByType(acc,name);
        return toHTML(acc);
    }

    public String getAllAsHTML(){
        return toHTML(accRepo.findAll());
    }
    
    public Accesorie readById(long id){
        if(accRepo.findById(id).isPresent()){
            return accRepo.findById(id).get();
        }
        throw new EntityNotFoundException("Accesorie wit id="+id+" not found");
    }

    private List<Accesorie> sortByType(List<Accesorie> acc,String[] names){
        if(names==null){return acc;}
        return acc.stream().filter(a->Arrays.asList(names).contains(""+a.getType()))
                .collect(Collectors.toList());
    }

    @Tool
    public List<Accesorie> getAll(){
        return accRepo.findAll();
    }   
}
