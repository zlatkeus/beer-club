package pl.beerclub.beer_club.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import pl.beerclub.beer_club.dto.CouponsBackupDto;
import pl.beerclub.beer_club.dto.OrderExportDto;
import pl.beerclub.beer_club.dto.OrderItemExportDto;
import pl.beerclub.beer_club.dto.UserExportDto;
import pl.beerclub.beer_club.dto.UserImportDto;
import pl.beerclub.beer_club.model.Beer;
import pl.beerclub.beer_club.model.Coupon;
import pl.beerclub.beer_club.model.CouponStatus;
import pl.beerclub.beer_club.model.CouponTemplate;
import pl.beerclub.beer_club.model.Order;
import pl.beerclub.beer_club.model.OrderItem;
import pl.beerclub.beer_club.model.OrderStatus;
import pl.beerclub.beer_club.model.PointTransaction;
import pl.beerclub.beer_club.model.PointTransactionType;
import pl.beerclub.beer_club.model.Role;
import pl.beerclub.beer_club.model.User;
import pl.beerclub.beer_club.repository.BeerRepository;
import pl.beerclub.beer_club.repository.CouponRepository;
import pl.beerclub.beer_club.repository.CouponTemplateRepository;
import pl.beerclub.beer_club.repository.OrderItemRepository;
import pl.beerclub.beer_club.repository.OrderRepository;
import pl.beerclub.beer_club.repository.PointTransactionRepository;
import pl.beerclub.beer_club.repository.UserRepository;
import pl.beerclub.beer_club.service.BeerService;
import pl.beerclub.beer_club.service.UserService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/data")
@Tag(name = "Import and export", description = "JSON backup for beers, users, orders, coupons and points (admin only)")
public class DataImportExportController {
    private static final Set<Role> IMPORTABLE_ROLES = Set.of(Role.ROLE_CLIENT, Role.ROLE_ADMIN);

    private final BeerService beerService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final BeerRepository beerRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CouponRepository couponRepository;
    private final CouponTemplateRepository couponTemplateRepository;
    private final PointTransactionRepository pointTransactionRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    public DataImportExportController(BeerService beerService, UserService userService,
                                      UserRepository userRepository, BeerRepository beerRepository,
                                      OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                                      CouponRepository couponRepository, CouponTemplateRepository couponTemplateRepository,
                                      PointTransactionRepository pointTransactionRepository,
                                      PasswordEncoder passwordEncoder) {
        this.beerService = beerService;
        this.userService = userService;
        this.userRepository = userRepository;
        this.beerRepository = beerRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.couponRepository = couponRepository;
        this.couponTemplateRepository = couponTemplateRepository;
        this.pointTransactionRepository = pointTransactionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // --- BEERS ---

    @GetMapping(value = "/beers/export", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Export beers to JSON")
    public ResponseEntity<List<Beer>> exportBeers() {
        return jsonFile("beers.json", beerService.getAllBeers());
    }

    @PostMapping(value = "/beers/import", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Import beers from JSON")
    public ResponseEntity<Map<String, Integer>> importBeers(@RequestBody List<Beer> beers) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("imported", beerService.importBeers(beers).size()));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    // --- USERS ---

    @GetMapping(value = "/users/export", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Export user profiles to JSON without passwords")
    public ResponseEntity<List<UserExportDto>> exportUsers() {
        List<UserExportDto> users = userService.getAllUsers().stream()
                .map(user -> new UserExportDto(user.getUsername(), user.getEmail(), user.getName(),
                        user.getPoints(), user.getRoles() == null ? Set.of() : Set.copyOf(user.getRoles())))
                .toList();
        return jsonFile("users.json", users);
    }

    @PostMapping(value = "/users/import", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Import or update user profiles from JSON")
    public ResponseEntity<Map<String, Integer>> importUsers(@RequestBody List<UserImportDto> imports) {
        if (imports == null || imports.isEmpty()) {
            throw badRequest("The JSON file must contain at least one user.");
        }

        Set<String> usernamesInFile = new HashSet<>();
        Set<String> emailsInFile = new HashSet<>();
        List<User> preparedUsers = new ArrayList<>();
        int created = 0;
        int updated = 0;
        for (UserImportDto input : imports) {
            validateUser(input, usernamesInFile, emailsInFile);
            User existing = userRepository.findByUsername(input.username()).orElse(null);
            User emailOwner = userRepository.findByEmail(input.email()).orElse(null);
            if (emailOwner != null && !emailOwner.getUsername().equals(input.username())) {
                throw badRequest("Email is already used by another username: " + input.email());
            }
            if (existing == null && (input.password() == null || input.password().isBlank()
                    || input.password().length() < 8)) {
                throw badRequest("New users must have a password of at least 8 characters.");
            }

            Set<Role> roles = input.roles() == null || input.roles().isEmpty()
                    ? Set.of(Role.ROLE_CLIENT) : Set.copyOf(input.roles());
            User user = existing == null
                    ? new User(null, input.username(), input.email(), passwordEncoder.encode(input.password()),
                            input.name(), input.points(), roles)
                    : existing;
            if (existing != null) {
                user.setEmail(input.email());
                user.setName(input.name());
                user.setPoints(input.points());
                user.setRoles(roles);
                if (input.password() != null && !input.password().isBlank()) {
                    if (input.password().length() < 8) {
                        throw badRequest("Passwords must contain at least 8 characters.");
                    }
                    user.setPassword(passwordEncoder.encode(input.password()));
                }
                updated++;
            } else {
                created++;
            }
            preparedUsers.add(user);
        }
        userRepository.saveAll(preparedUsers);
        return ResponseEntity.ok(Map.of("created", created, "updated", updated));
    }

    // --- ORDERS ---

    @GetMapping(value = "/orders/export", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Export orders to JSON")
    public ResponseEntity<List<OrderExportDto>> exportOrders() {
        List<Order> orders = orderRepository.findAll();
        List<OrderExportDto> dtos = orders.stream().map(order -> {
            List<OrderItem> items = order.getOrderItems();
            if (items == null || items.isEmpty()) {
                items = orderItemRepository.findByOrderId(order.getId());
            }
            List<OrderItemExportDto> itemDtos = items == null ? List.of() : items.stream().map(item -> {
                String beerId = item.getBeer() != null ? item.getBeer().getId() : null;
                String beerName = item.getBeer() != null ? item.getBeer().getName() : "Piwo";
                return new OrderItemExportDto(beerId, beerName, item.getQuantity(), item.getUnitPrice());
            }).toList();

            String userEmail = order.getUser() != null ? order.getUser().getEmail() : "klient@beerclub.pl";
            String userName = order.getUser() != null ? order.getUser().getName() : "Klient";

            return new OrderExportDto(
                    order.getId(),
                    userEmail,
                    userName,
                    itemDtos,
                    order.getTotalPrice(),
                    order.getDiscountAmount(),
                    order.getCouponCode(),
                    order.getStatus(),
                    order.getCreatedAt()
            );
        }).toList();
        return jsonFile("orders.json", dtos);
    }

    @PostMapping(value = "/orders/import", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Import orders from JSON")
    public ResponseEntity<Map<String, Integer>> importOrders(@RequestBody List<OrderExportDto> imports) {
        if (imports == null || imports.isEmpty()) {
            throw badRequest("The JSON file must contain at least one order.");
        }
        int count = 0;
        for (OrderExportDto dto : imports) {
            if (isBlank(dto.userEmail())) {
                throw badRequest("Every order must have a userEmail.");
            }
            User user = userRepository.findByEmail(dto.userEmail())
                    .orElseGet(() -> userRepository.findByUsername(dto.userEmail())
                    .orElseGet(() -> {
                        String username = dto.userEmail().contains("@")
                                ? dto.userEmail().substring(0, dto.userEmail().indexOf('@'))
                                : dto.userEmail();
                        if (Boolean.TRUE.equals(userRepository.existsByUsername(username))) {
                            username = username + "_" + UUID.randomUUID().toString().substring(0, 5);
                        }
                        User newUser = new User(null, username, dto.userEmail(),
                                passwordEncoder.encode(UUID.randomUUID().toString()),
                                dto.userName() != null ? dto.userName() : username, 0, Set.of(Role.ROLE_CLIENT));
                        return userRepository.save(newUser);
                    }));

            List<OrderItem> orderItems = new ArrayList<>();
            if (dto.items() != null) {
                for (OrderItemExportDto itemDto : dto.items()) {
                    Beer beer = null;
                    if (itemDto.beerId() != null) {
                        beer = beerRepository.findById(itemDto.beerId()).orElse(null);
                    }
                    if (beer == null && itemDto.beerName() != null) {
                        beer = beerRepository.findByName(itemDto.beerName()).orElse(null);
                    }
                    if (beer == null) {
                        beer = beerRepository.save(new Beer(
                                itemDto.beerName() != null ? itemDto.beerName() : "Imported Beer",
                                "Piwo z importu",
                                itemDto.unitPrice(),
                                "Inne",
                                5.0,
                                500,
                                true,
                                null
                        ));
                    }
                    OrderItem item = new OrderItem(beer, itemDto.quantity(), itemDto.unitPrice());
                    orderItems.add(orderItemRepository.save(item));
                }
            }

            Order order = new Order();
            if (dto.id() != null && !dto.id().isBlank() && !orderRepository.existsById(dto.id())) {
                order.setId(dto.id());
            }
            order.setUser(user);
            order.setOrderItems(orderItems);
            order.setTotalPrice(dto.totalPrice());
            order.setDiscountAmount(dto.discountAmount());
            order.setCouponCode(dto.couponCode());
            order.setStatus(dto.status() != null ? dto.status() : OrderStatus.SUBMITTED);
            order.setCreatedAt(dto.createdAt() != null ? dto.createdAt() : LocalDateTime.now());

            Order savedOrder = orderRepository.save(order);
            for (OrderItem item : orderItems) {
                item.setOrder(savedOrder);
                orderItemRepository.save(item);
            }
            count++;
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("imported", count));
    }

    // --- COUPONS ---

    @GetMapping(value = "/coupons/export", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Export coupon templates and customer coupons to JSON")
    public ResponseEntity<CouponsBackupDto> exportCoupons() {
        List<CouponTemplate> templates = couponTemplateRepository.findAll();
        List<Coupon> coupons = couponRepository.findAll();
        return jsonFile("coupons.json", new CouponsBackupDto(templates, coupons));
    }

    @PostMapping(value = "/coupons/import", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Import coupon templates and customer coupons from JSON")
    public ResponseEntity<Map<String, Integer>> importCoupons(@RequestBody String json) {
        if (json == null || json.isBlank()) {
            throw badRequest("JSON content cannot be empty.");
        }
        int templatesImported = 0;
        int couponsImported = 0;

        try {
            JsonNode root = objectMapper.readTree(json);
            if (root.isObject() && (root.has("templates") || root.has("coupons"))) {
                if (root.has("templates") && root.get("templates").isArray()) {
                    List<CouponTemplate> templates = objectMapper.readerForListOf(CouponTemplate.class)
                            .readValue(root.get("templates"));
                    templatesImported += importCouponTemplates(templates);
                }
                if (root.has("coupons") && root.get("coupons").isArray()) {
                    List<Coupon> coupons = objectMapper.readerForListOf(Coupon.class)
                            .readValue(root.get("coupons"));
                    couponsImported += importCustomerCoupons(coupons);
                }
            } else if (root.isArray() && !root.isEmpty()) {
                JsonNode first = root.get(0);
                if (first.has("code")) {
                    List<Coupon> coupons = objectMapper.readerForListOf(Coupon.class).readValue(root);
                    couponsImported += importCustomerCoupons(coupons);
                } else {
                    List<CouponTemplate> templates = objectMapper.readerForListOf(CouponTemplate.class).readValue(root);
                    templatesImported += importCouponTemplates(templates);
                }
            } else {
                throw badRequest("Invalid JSON format for coupons.");
            }
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw badRequest("Failed to parse coupons JSON: " + e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("importedTemplates", templatesImported, "importedCoupons", couponsImported));
    }

    private int importCouponTemplates(List<CouponTemplate> templates) {
        if (templates == null) return 0;
        int count = 0;
        for (CouponTemplate t : templates) {
            if (isBlank(t.getName())) continue;
            CouponTemplate template = null;
            if (t.getId() != null) {
                template = couponTemplateRepository.findById(t.getId()).orElse(null);
            }
            if (template == null) {
                template = new CouponTemplate();
            }
            template.setName(t.getName());
            template.setDescription(t.getDescription());
            template.setPointsCost(t.getPointsCost());
            template.setDiscountType(t.getDiscountType() != null ? t.getDiscountType() : "PERCENTAGE");
            template.setDiscountValue(t.getDiscountValue());
            template.setActive(t.isActive());
            couponTemplateRepository.save(template);
            count++;
        }
        return count;
    }

    private int importCustomerCoupons(List<Coupon> coupons) {
        if (coupons == null) return 0;
        int count = 0;
        for (Coupon c : coupons) {
            if (isBlank(c.getCode())) continue;
            Coupon coupon = couponRepository.findByCode(c.getCode()).orElse(new Coupon());
            coupon.setCode(c.getCode());
            coupon.setTemplateId(c.getTemplateId());
            coupon.setName(c.getName() != null ? c.getName() : "Kupon");
            coupon.setDescription(c.getDescription());
            coupon.setPointsCost(c.getPointsCost());
            coupon.setDiscountType(c.getDiscountType() != null ? c.getDiscountType() : "PERCENTAGE");
            coupon.setDiscountValue(c.getDiscountValue());
            coupon.setUserEmail(c.getUserEmail());
            coupon.setStatus(c.getStatus() != null ? c.getStatus() : CouponStatus.ACTIVE);
            coupon.setCreatedAt(c.getCreatedAt() != null ? c.getCreatedAt() : LocalDateTime.now());
            coupon.setExpiresAt(c.getExpiresAt() != null ? c.getExpiresAt() : LocalDateTime.now().plusDays(30));
            coupon.setUsedAt(c.getUsedAt());
            couponRepository.save(coupon);
            count++;
        }
        return count;
    }

    // --- POINTS TRANSACTIONS ---

    @GetMapping(value = "/points/export", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Export loyalty point transactions history to JSON")
    public ResponseEntity<List<PointTransaction>> exportPoints() {
        return jsonFile("points.json", pointTransactionRepository.findAll());
    }

    @PostMapping(value = "/points/import", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Import loyalty point transactions from JSON")
    public ResponseEntity<Map<String, Integer>> importPoints(@RequestBody List<PointTransaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            throw badRequest("The JSON file must contain at least one point transaction.");
        }
        int count = 0;
        for (PointTransaction pt : transactions) {
            if (pt.getUserEmail() == null && pt.getUserId() == null) {
                throw badRequest("Every transaction must have userEmail or userId.");
            }
            if (pt.getUserId() == null && pt.getUserEmail() != null) {
                userRepository.findByEmail(pt.getUserEmail()).ifPresent(u -> pt.setUserId(u.getId()));
            }
            if (pt.getType() == null) {
                pt.setType(PointTransactionType.EARNED);
            }
            if (pt.getCreatedAt() == null) {
                pt.setCreatedAt(LocalDateTime.now());
            }
            pointTransactionRepository.save(pt);
            count++;
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("imported", count));
    }

    // --- HELPERS ---

    private void validateUser(UserImportDto input, Set<String> usernames, Set<String> emails) {
        if (input == null || isBlank(input.username()) || isBlank(input.email()) || isBlank(input.name())) {
            throw badRequest("Every user must have a username, email, and name.");
        }
        if (input.points() < 0) {
            throw badRequest("User points cannot be negative.");
        }
        if (!usernames.add(input.username()) || !emails.add(input.email())) {
            throw badRequest("The JSON file contains duplicate usernames or emails.");
        }
        if (input.roles() != null && !IMPORTABLE_ROLES.containsAll(input.roles())) {
            throw badRequest("Only ROLE_CLIENT and ROLE_ADMIN can be imported.");
        }
        if (input.password() != null && !input.password().isBlank() && input.password().length() < 8) {
            throw badRequest("Passwords must contain at least 8 characters.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private <T> ResponseEntity<T> jsonFile(String filename, T body) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(body);
    }
}
