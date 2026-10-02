package com.springboot.Controller.CommonApi;

import com.springboot.Utility.Response;
import com.springboot.Service.Common.CommonService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/common-api")
@RequiredArgsConstructor
public class CommonApiController {

    private final CommonService commonService;

    @GetMapping("/financial-year")
    public ResponseEntity<?> getFinancialYearDetails(@RequestParam Map<String,Object> param, HttpServletRequest request){
        return new ResponseEntity<>(new Response<>("Successfully",true,commonService.getFinancialYear(param,request)), HttpStatus.OK);
    }

    @GetMapping("/country")
    public ResponseEntity<?> getCountry(@RequestParam Map<String,Object> param, HttpServletRequest request){
        return new ResponseEntity<>(new Response<>("Successfully",true,commonService.getCountry(param,request)), HttpStatus.OK);
    }

    @GetMapping("/states/{countryId}")
    public ResponseEntity<?> getStates(@PathVariable("countryId") Long countryId, HttpServletRequest request){
        return new ResponseEntity<>(new Response<>("Successfully",true,commonService.getStates(countryId,request)), HttpStatus.OK);
    }

    @GetMapping("/cities/{stateId}")
    public ResponseEntity<?> getCities(@PathVariable("stateId") Long statedId,HttpServletRequest request){
        return new ResponseEntity<>(new Response<>("Successfully",true,commonService.getCities(statedId,request)), HttpStatus.OK);
    }

}
