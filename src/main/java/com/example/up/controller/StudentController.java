package com.example.up.controller;

import com.example.up.model.StudentModel;
import com.example.up.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;


//Основная бизнес-логика нашего проекта
@Controller
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping("/")
    public String rootRedirect() {
        return "redirect:/students";
    }

    @GetMapping("/students")
    public String getAllStudents(@RequestParam(required = false) String name,
                                 @RequestParam(required = false) String lastName,
                                 @RequestParam(required = false) String firstName,
                                 @RequestParam(required = false, defaultValue = "false") boolean includeDeleted,
                                 @RequestParam(required = false, defaultValue = "0") int page,
                                 Model model) {
        // фиксированный размер страницы 10 элементов
        int size = 10;

        var filtered = studentService.findByFilters(name, lastName, firstName, includeDeleted);

        int total = filtered.size();
        int totalPages = (int) Math.ceil((double) total / size);
        if (page < 0) {
            page = 0;
        } else if (page >= totalPages && totalPages > 0) {
            page = totalPages - 1;
        }

        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, total);
        if (fromIndex > toIndex) {
            fromIndex = 0;
            toIndex = Math.min(size, total);
        }

        var pageStudents = filtered.subList(fromIndex, toIndex);

        model.addAttribute("students", pageStudents); // вывод текущей страницы
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageSize", size);

        // сохраняем критерии фильтрации, чтобы не терять их при переключении страниц
        model.addAttribute("nameFilter", name);
        model.addAttribute("lastNameFilter", lastName);
        model.addAttribute("firstNameFilter", firstName);
        model.addAttribute("includeDeleted", includeDeleted);

        return "studentList";
    }

    @PostMapping("/students/add")
    public String addStudent(@RequestParam String name,
                             @RequestParam String lastName,
                             @RequestParam String firstName,
                             @RequestParam String middleName) {
        StudentModel newStudent = new StudentModel(0, name, lastName, firstName, middleName); // тут мы получаем данные с главных полей, id задается автоматически из нашего репозитория
        studentService.addStudent(newStudent); // добавление студента в оперативную память(после перезапуска проекта, все данные стираются)
        return "redirect:/students"; // Здесь мы с вами используем redirect на наш GetMapping, чтобы не создавать много однотипных страниц, считай просто презагружаем страницу с новыми данными
    }

    @PostMapping("/students/update")
    public String updateStudent(@RequestParam int id,
                                @RequestParam String name,
                                @RequestParam String lastName,
                                @RequestParam String firstName,
                                @RequestParam String middleName) {
        StudentModel updatedStudent = new StudentModel(id, name, lastName, firstName, middleName); // Получаем новые данные из полей для обновления
        studentService.updateStudent(updatedStudent); // Ссылаемся на наш сервис для обновления по id
        return "redirect:/students"; // Здесь мы с вами используем redirect на наш GetMapping, чтобы не создавать много однотипных страниц, считай просто презагружаем страницу с новыми данными
    }

    @PostMapping("/students/delete")
    public String deleteStudent(@RequestParam int id,
                                @RequestParam(defaultValue = "physical") String type) {
        // type = physical / logical
        if ("logical".equalsIgnoreCase(type)) {
            studentService.logicalDeleteStudent(id);
        } else {
            studentService.deleteStudent(id);
        }
        return "redirect:/students"; // Здесь мы с вами используем redirect на наш GetMapping, чтобы не создавать много однотипных страниц, считай просто презагружаем страницу с новыми данными
    }

    @PostMapping("/students/delete-many")
    public String deleteMany(@RequestParam(name = "ids", required = false) java.util.List<Integer> ids,
                             @RequestParam(defaultValue = "physical") String type) {
        boolean logical = "logical".equalsIgnoreCase(type);
        studentService.deleteStudents(ids, logical);
        return "redirect:/students";
    }
}
