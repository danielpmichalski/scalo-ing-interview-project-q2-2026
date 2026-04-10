package com.example.notifier.api;

import com.example.notifier.api.dto.TemplateRequest;
import com.example.notifier.api.dto.TemplateResponse;
import com.example.notifier.mapper.TemplateMapper;
import com.example.notifier.service.TemplateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/templates")
@RequiredArgsConstructor
public class TemplateController {

  private final TemplateService templateService;
  private final TemplateMapper templateMapper;

  @GetMapping
  public List<TemplateResponse> getAll() {
    return templateMapper.toResponseList(templateService.findAll());
  }

  @GetMapping("/{id}")
  public TemplateResponse getById(@PathVariable String id) {
    return templateMapper.toResponse(templateService.findById(id));
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public TemplateResponse create(@RequestBody @Valid TemplateRequest request) {
    return templateMapper.toResponse(
      templateService.create(templateMapper.toEntity(request)));
  }

  @PutMapping("/{id}")
  public TemplateResponse update(@PathVariable String id,
                                 @RequestBody @Valid TemplateRequest request) {
    return templateMapper.toResponse(
      templateService.update(id, templateMapper.toEntity(request)));
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable String id) {
    templateService.delete(id);
  }
}
