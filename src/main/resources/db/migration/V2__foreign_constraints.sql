-- Organization
alter table organization
    add constraint fk_org_created_by
        foreign key (created_by) references users(id),
    add constraint fk_org_updated_by
        foreign key (updated_by) references users(id);


-- Organization location
alter table organization_location
    add constraint fk_location_org
        foreign key (organization_id) references organization(id),
    add constraint fk_loc_created_by
        foreign key (created_by) references users(id),
    add constraint fk_loc_updated_by
        foreign key (updated_by) references users(id);


-- Users
alter table users
    add constraint fk_user_org
        foreign key (organization_id) references organization(id),
    add constraint fk_user_created_by
        foreign key (created_by) references users(id),
    add constraint fk_user_updated_by
        foreign key (updated_by) references users(id);


-- Rooms
alter table rooms
    add constraint fk_room_org
        foreign key (organization_id) references organization(id),
    add constraint fk_room_location_org
        foreign key (organization_location_id, organization_id)
        references organization_location(id, organization_id),
    add constraint fk_room_created_by
        foreign key (created_by) references users(id),
    add constraint fk_room_updated_by
        foreign key (updated_by) references users(id);


-- Reservations
alter table reservations
    add constraint fk_reservation_org
        foreign key (organization_id) references organization(id),
    add constraint fk_reservation_room_org
        foreign key (room_id, organization_id)
        references rooms(id, organization_id),
    add constraint fk_reservation_user_org
        foreign key (user_id, organization_id)
        references users(id, organization_id),
    add constraint fk_reservation_created_by
        foreign key (created_by) references users(id),
    add constraint fk_reservation_updated_by
        foreign key (updated_by) references users(id);