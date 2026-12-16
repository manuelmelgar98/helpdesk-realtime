package io.github.manuelmelgar98.helpdesk.tickets;

import io.github.manuelmelgar98.helpdesk.shared.ResourceNotFoundException;
import io.github.manuelmelgar98.helpdesk.users.User;
import io.github.manuelmelgar98.helpdesk.users.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Transactional
    public TicketResponse create(CreateTicketRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", request.categoryId()));

        User requester = userRepository.findById(request.requesterId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", request.requesterId()));

        Ticket ticket = new Ticket(
                request.title(),
                request.description(),
                request.priority(),
                category,
                requester
        );

        Ticket savedTicket = ticketRepository.save(ticket);

        return TicketResponse.from(savedTicket);
    }

    public TicketResponse findById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", id));
        return TicketResponse.from(ticket);
    }

    public Page<TicketSummaryResponse> findAll(TicketStatus status, Pageable pageable) {
        return ticketRepository.findAllWithCategory(status, pageable)
                .map(TicketSummaryResponse::from);
    }

    @Transactional
    public TicketResponse assign(Long ticketId, Long technicianId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", ticketId));

        User technician = userRepository.findById(technicianId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", technicianId));

        ticket.assignTo(technician);
        ticketRepository.flush();

        return TicketResponse.from(ticket);
    }

    @Transactional
    public TicketResponse changeStatus(Long ticketId, TicketStatus newStatus) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", ticketId));

        ticket.changeStatus(newStatus);
        ticketRepository.flush();

        return TicketResponse.from(ticket);
    }

}
