package YahiaLahnin.example.SpringSchoolProject.web;

import YahiaLahnin.example.SpringSchoolProject.dto.MessageDTO;
import YahiaLahnin.example.SpringSchoolProject.dto.SendMessageDTO;
import YahiaLahnin.example.SpringSchoolProject.security.UserDetailsImpl;
import YahiaLahnin.example.SpringSchoolProject.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class InboxController {
    
    private final MessageService messageService;
    
    @GetMapping("/inbox")
    public String inbox(@RequestParam(required = false) Long userId,
                       @RequestParam(required = false) String error,
                       @AuthenticationPrincipal UserDetailsImpl userDetails,
                       Model model) {
        Long currentUserId = userDetails.getId();
        
        if (userId != null) {
            List<MessageDTO> conversation = messageService.getConversation(currentUserId, userId);
            model.addAttribute("conversation", conversation);
            model.addAttribute("otherUserId", userId);
        } else {
            List<MessageDTO> allMessages = messageService.getAllMessagesForUser(currentUserId);
            model.addAttribute("messages", allMessages);
        }
        
        model.addAttribute("currentUserId", currentUserId);
        if (error != null) model.addAttribute("error", error);
        
        return "inbox/index";
    }
    
    @PostMapping("/inbox/send")
    public String sendMessage(@RequestParam Long receiverId,
                             @RequestParam String content,
                             @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            SendMessageDTO dto = new SendMessageDTO();
            dto.setReceiverId(receiverId);
            dto.setContent(content);
            messageService.sendMessage(userDetails.getId(), dto);
            return "redirect:/inbox?userId=" + receiverId;
        } catch (Exception e) {
            return "redirect:/inbox?error=" + e.getMessage().replace(" ", "+");
        }
    }
}
