package com.example.MemorialLedger.Order;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/production")
public class ProductionController {
    private final OrderRepository repo;

    public ProductionController(OrderRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public String board(Model model) {
        //orders categorized by status
        Map<Status, List<Order>> board = new LinkedHashMap<>();
        //statuses array
        Status[] allStatuses = Status.values();
        //create the emoty collumns
        for (int i = 0; i < allStatuses.length; i++) {
            Status status = allStatuses[i];
            List<Order> emptyList = new ArrayList<>();
            board.put(status, emptyList);
        }
        //load orders and sort them
        List<Order> all = repo.findAll();
        //order by deadline
        //earlier should come first
        all.sort((a, b) -> {
            if (a.getDeadline() == null && b.getDeadline() == null) return 0;
            if (a.getDeadline() == null) return 1;
            if (b.getDeadline() == null) return -1;
            return a.getDeadline().compareTo(b.getDeadline());
        });
        //put each order in its column
        for (Order o : all) {
            Status s = o.getStatus();
            if (s == null) {
                s = Status.Ordered;   // orders without a status go to the first column
            }
            board.get(s).add(o);
        }
        model.addAttribute("board", board);
        return "production/production";
    }

    @PostMapping("/{id}/move")
    public String move(@PathVariable UUID id, @RequestParam String dir) {
        Order order = repo.findById(id).orElseThrow();
        Status[] all = Status.values();
        int current = 0;
        if(order.getStatus() !=  null){
            current = order.getStatus().ordinal();
    }
        int target;
        if(dir.equals("next")){
            target = current + 1;
        } else {
        target = current - 1;
    }
        if (target >= 0 && target < all.length) {
            order.setStatus(all[target]);
            repo.save(order);
        }
        return "redirect:/production";
    }
}