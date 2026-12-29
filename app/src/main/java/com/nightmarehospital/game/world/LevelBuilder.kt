package com.nightmarehospital.game.world

import com.nightmarehospital.game.core.ItemType
import com.nightmarehospital.game.math.Vec3

object LevelBuilder {

    fun buildHospital(): HospitalMap {
        val rooms = listOf(
            RoomZone("RECEPTION", -6f, -4f, 6f, 6f, "floor_tile_dirty.png", "wall_plaster_dirty.png", true, 3f),
            RoomZone("WEST CORRIDOR", -18f, -7f, 18f, -4f, "floor_tile_dirty.png", "wall_plaster_dirty.png", true, 6f),
            RoomZone("NORTH CORRIDOR", -3f, -17f, 3f, -7f, "floor_tile_dirty.png", "wall_plaster_dirty.png", true, 3f),
            RoomZone("PATIENT WARD", -16f, -4f, -6f, 6f, "floor_tile_dirty.png", "wall_plaster_dirty.png", true, 3f),
            RoomZone("OPERATING ROOM", 6f, -4f, 16f, 6f, "floor_concrete_blood.png", "wall_plaster_dirty.png", true, 3f),
            RoomZone("SECURITY ROOM", -16f, -17f, -6f, -7f, "floor_tile_dirty.png", "wall_plaster_dirty.png", true, 3f),
            RoomZone("LABORATORY", 6f, -17f, 16f, -7f, "floor_tile_dirty.png", "wall_plaster_dirty.png", true, 3f),
            RoomZone("STORAGE ROOM", -22f, -17f, -16f, -7f, "floor_concrete_blood.png", "wall_plaster_dirty.png", true, 2f),
            RoomZone("BASEMENT", -6f, -23f, 6f, -17f, "floor_concrete_blood.png", "wall_plaster_dirty.png", true, 3f),
            RoomZone("GENERATOR ROOM", 6f, -23f, 16f, -17f, "floor_concrete_blood.png", "metal_rusted.png", true, 3f),
            RoomZone("PARKING GARAGE", -22f, 6f, -6f, 20f, "parking_asphalt.png", "wall_plaster_dirty.png", true, 4f),
            RoomZone("ROOFTOP", 6f, 6f, 22f, 20f, "rooftop_gravel.png", "metal_rusted.png", false, 4f)
        )

        val walls = ArrayList<WallBox>()
        fun wall(x1: Float, z1: Float, x2: Float, z2: Float, h: Float = 3.2f, tex: String = "wall_plaster_dirty.png") {
            val sx = kotlin.math.abs(x2 - x1).coerceAtLeast(0.32f)
            val sz = kotlin.math.abs(z2 - z1).coerceAtLeast(0.32f)
            val cx = (x1 + x2) * 0.5f
            val cz = (z1 + z2) * 0.5f
            walls.add(
                WallBox(
                    cx, h * 0.5f, cz, sx, h, sz, tex,
                    if (tex == "wall_plaster_dirty.png") "wall_plaster_normal.png" else "",
                    (sx.coerceAtLeast(sz) / 3.5f).coerceAtLeast(1f), 1f
                )
            )
        }

        // Outer hospital perimeter
        wall(-22f, -23f, 16f, -23f)       // Far north wall
        wall(-22f, -23f, -22f, 20f)       // Far west wall
        wall(-22f, 20f, -6f, 20f)         // Garage south wall
        wall(-6f, 6f, -2f, 6f)            // Reception south-left
        wall(2f, 6f, 6f, 6f)              // Reception south-right (Main Exit gap at x:-2..2)
        wall(6f, 20f, 22f, 20f, 1.4f, "metal_rusted.png")  // Rooftop south railing
        wall(22f, 6f, 22f, 20f, 1.4f, "metal_rusted.png")  // Rooftop east railing
        wall(16f, -23f, 16f, 6f)          // East building wall

        // Internal partition walls with doorway openings
        // Reception vs Patient Ward (gap at z: 0..2)
        wall(-6f, -4f, -6f, -0.5f)
        wall(-6f, 2.5f, -6f, 6f)
        // Reception vs Operating Room (gap at z: 0..2)
        wall(6f, -4f, 6f, -0.5f)
        wall(6f, 2.5f, 6f, 6f)
        // Reception north wall vs Main Corridor (gap at x: -2..2)
        wall(-6f, -4f, -2f, -4f)
        wall(2f, -4f, 6f, -4f)
        // Patient Ward vs Corridor (gap at x: -12..-9)
        wall(-16f, -4f, -12.5f, -4f)
        wall(-8.5f, -4f, -6f, -4f)
        // Operating Room vs Corridor (gap at x: 9..12)
        wall(6f, -4f, 8.5f, -4f)
        wall(12.5f, -4f, 16f, -4f)

        // North side of corridor (-7)
        // Security Room (gap at x: -12..-9)
        wall(-16f, -7f, -12.5f, -7f)
        wall(-8.5f, -7f, -3f, -7f)
        // Lab (gap at x: 9..12)
        wall(3f, -7f, 8.5f, -7f)
        wall(12.5f, -7f, 16f, -7f)
        // Storage Room (gap at z: -13..-11)
        wall(-16f, -17f, -16f, -13.5f)
        wall(-16f, -10.5f, -16f, -7f)
        // North Corridor -> Basement (gap at x: -1.5..1.5)
        wall(-6f, -17f, -1.8f, -17f)
        wall(1.8f, -17f, 6f, -17f)
        // Basement -> Generator Room (gap at z: -21..-19)
        wall(6f, -23f, 6f, -21.2f)
        wall(6f, -18.8f, 6f, -17f)
        // Garage divider (gap from Patient Ward at x: -12..-9)
        wall(-22f, 6f, -12.5f, 6f)
        wall(-8.5f, 6f, -6f, 6f)
        // Rooftop divider (gap from Operating Room at x: 9..12)
        wall(6f, 6f, 8.5f, 6f)
        wall(12.5f, 6f, 22f, 6f)
        // Parking Garage east wall
        wall(-6f, 6f, -6f, 20f)
        // Rooftop west wall
        wall(6f, 6f, 6f, 20f)

        // Doors (locked & unlocked)
        val doors = listOf(
            DoorEntity("door_ward", "Patient Ward Door", Vec3(-6f, 0f, 1f), 90f, isLocked = false),
            DoorEntity("door_or", "Operating Room Door", Vec3(6f, 0f, 1f), 90f, isLocked = false),
            DoorEntity("door_sec", "Security Room Door", Vec3(-10.5f, 0f, -7f), 0f, isLocked = false),
            DoorEntity("door_lab", "Laboratory Door", Vec3(10.5f, 0f, -7f), 0f, isLocked = false),
            DoorEntity("door_storage", "Storage Door", Vec3(-16f, 0f, -12f), 90f, isLocked = false),
            DoorEntity("door_basement", "Basement Door", Vec3(0f, 0f, -17f), 0f, isLocked = false),
            DoorEntity("door_gen", "Generator Room Door", Vec3(6f, 0f, -20f), 90f, isLocked = false),
            DoorEntity("door_garage", "Parking Garage Door", Vec3(-10.5f, 0f, 6f), 0f, isLocked = false),
            DoorEntity("door_roof", "Rooftop Access Door", Vec3(10.5f, 0f, 6f), 0f, isLocked = true, requiredItem = ItemType.ROOFTOP_KEY),
            DoorEntity("door_main_exit", "Main Entrance", Vec3(0f, 0f, 6f), 0f, isLocked = true, requiresPower = true)
        )

        // Detailed 3D furniture & props (GLB models!)
        val props = listOf(
            // Reception
            PropInstance("desk_computer.glb", Vec3(-3.0f, 0f, 2.2f), 180f, 1.0f, 0.8f, 0.4f),
            PropInstance("wheelchair.glb", Vec3(3.4f, 0f, -1.6f), -45f, 1.0f, 0.35f, 0.35f),
            PropInstance("cabinet.glb", Vec3(4.8f, 0f, 4.6f), 180f, 1.0f, 0.45f, 0.25f),
            // Patient Ward
            PropInstance("hospital_bed.glb", Vec3(-13.8f, 0f, 3.2f), 0f, 1.0f, 0.55f, 1.0f),
            PropInstance("hospital_bed.glb", Vec3(-8.5f, 0f, 3.2f), 0f, 1.0f, 0.55f, 1.0f),
            PropInstance("iv_stand.glb", Vec3(-12.7f, 0f, 2.5f), 0f, 1.0f, 0.2f, 0.2f),
            PropInstance("wardrobe.glb", Vec3(-15.1f, 0f, -2.0f), 90f, 1.0f, 0.4f, 0.6f),
            // Operating Room
            PropInstance("surgical_table.glb", Vec3(11.0f, 0f, 1.2f), 0f, 1.0f, 0.5f, 1.0f),
            PropInstance("iv_stand.glb", Vec3(12.2f, 0f, 0.6f), 0f, 1.0f, 0.2f, 0.2f),
            PropInstance("cabinet.glb", Vec3(15.0f, 0f, -2.5f), -90f, 1.0f, 0.28f, 0.48f),
            // Security Room
            PropInstance("desk_computer.glb", Vec3(-12.5f, 0f, -14.2f), 0f, 1.0f, 0.8f, 0.4f),
            PropInstance("cabinet.glb", Vec3(-7.4f, 0f, -15.5f), 0f, 1.0f, 0.45f, 0.25f),
            PropInstance("wardrobe.glb", Vec3(-15.0f, 0f, -15.0f), 90f, 1.0f, 0.4f, 0.6f),
            // Laboratory
            PropInstance("desk_computer.glb", Vec3(12.5f, 0f, -14.5f), 0f, 1.0f, 0.8f, 0.4f),
            PropInstance("cabinet.glb", Vec3(15.0f, 0f, -10.5f), -90f, 1.0f, 0.28f, 0.48f),
            PropInstance("surgical_table.glb", Vec3(9.0f, 0f, -13.0f), 90f, 0.9f, 0.9f, 0.45f),
            // Storage Room
            PropInstance("cabinet.glb", Vec3(-20.8f, 0f, -14.5f), 90f, 1.0f, 0.28f, 0.48f),
            PropInstance("wheelchair.glb", Vec3(-19.5f, 0f, -9.2f), 110f, 1.0f, 0.35f, 0.35f),
            PropInstance("wardrobe.glb", Vec3(-20.8f, 0f, -11.5f), 90f, 1.0f, 0.4f, 0.6f),
            // Basement & Generator Room
            PropInstance("generator.glb", Vec3(12.2f, 0f, -20.2f), 180f, 1.0f, 0.95f, 0.6f),
            PropInstance("cabinet.glb", Vec3(-4.5f, 0f, -21.8f), 0f, 1.0f, 0.45f, 0.25f),
            PropInstance("wheelchair.glb", Vec3(2.8f, 0f, -21.2f), 30f, 1.0f, 0.35f, 0.35f),
            // Parking Garage (Ambulance!)
            PropInstance("ambulance.glb", Vec3(-14.2f, 0f, 13.8f), 0f, 1.0f, 1.25f, 2.5f),
            // Rooftop (Helipad!)
            PropInstance("helicopter_pad.glb", Vec3(14.0f, 0f, 13.2f), 0f, 1.0f, 0f, 0f)
        )

        // Hiding spots (under beds & inside wardrobes)
        val hidingSpots = listOf(
            HidingSpot("hide_bed_1", HidingType.UNDER_BED, Vec3(-13.8f, 0f, 3.2f), Vec3(-12.2f, 0f, 3.2f), 90f),
            HidingSpot("hide_bed_2", HidingType.UNDER_BED, Vec3(-8.5f, 0f, 3.2f), Vec3(-10.1f, 0f, 3.2f), -90f),
            HidingSpot("hide_ward_1", HidingType.WARDROBE, Vec3(-15.0f, 0f, -2.0f), Vec3(-13.6f, 0f, -2.0f), 90f),
            HidingSpot("hide_ward_2", HidingType.WARDROBE, Vec3(-15.0f, 0f, -15.0f), Vec3(-13.6f, 0f, -15.0f), 90f),
            HidingSpot("hide_ward_3", HidingType.WARDROBE, Vec3(-20.6f, 0f, -11.5f), Vec3(-19.2f, 0f, -11.5f), 90f)
        )

        // Interactive items & documents
        val pickups = listOf(
            PickupEntity("item_screwdriver", ItemType.SCREWDRIVER, Vec3(-19.2f, 0.05f, -14.8f)),
            PickupEntity("item_pliers", ItemType.PLIERS, Vec3(14.0f, 0.05f, 3.8f)),
            PickupEntity("item_fuse", ItemType.FUSE, Vec3(13.8f, 0.05f, -11.0f)),
            PickupEntity("item_keycard", ItemType.SECURITY_CARD, Vec3(-10.2f, 0.05f, -15.2f)),
            PickupEntity("item_amb_key", ItemType.AMBULANCE_KEY, Vec3(-18.2f, 0.05f, -8.2f)),
            PickupEntity("item_roof_key", ItemType.ROOFTOP_KEY, Vec3(8.0f, 0.05f, -15.8f)),
            PickupEntity("item_beacon", ItemType.ROOFTOP_BEACON, Vec3(1.5f, 0.05f, -21.0f)),
            PickupEntity("item_battery_1", ItemType.BATTERY, Vec3(-3.8f, 0.05f, -1.8f)),
            PickupEntity("item_battery_2", ItemType.BATTERY, Vec3(9.2f, 0.05f, -21.4f)),
            PickupEntity("doc_1", ItemType.DOCUMENT_1, Vec3(-10.8f, 0.05f, 0.4f)),
            PickupEntity("doc_2", ItemType.DOCUMENT_2, Vec3(-13.8f, 0.05f, -11.4f)),
            PickupEntity("doc_3", ItemType.DOCUMENT_3, Vec3(11.6f, 0.05f, -9.2f)),
            PickupEntity("doc_4", ItemType.DOCUMENT_4, Vec3(-2.6f, 0.05f, -20.5f))
        )

        // Objective interactables
        val interactables = listOf(
            InteractableEntity("int_generator", InteractableType.GENERATOR_PANEL, "Generator Panel", Vec3(11.8f, 0f, -18.8f), 2.3f),
            InteractableEntity("int_security", InteractableType.SECURITY_TERMINAL, "Security Lock Terminal", Vec3(-12.5f, 0f, -13.0f), 2.2f),
            InteractableEntity("int_ambulance", InteractableType.AMBULANCE_ESCAPE, "Ambulance", Vec3(-14.2f, 0f, 13.8f), 3.4f),
            InteractableEntity("int_main_exit", InteractableType.MAIN_ENTRANCE_EXIT, "Main Entrance Exit", Vec3(0f, 0f, 5.4f), 2.2f),
            InteractableEntity("int_beacon", InteractableType.ROOFTOP_BEACON, "Rooftop Rescue Beacon", Vec3(14.0f, 0f, 13.2f), 3.2f)
        )

        // Environmental horror blood decals
        val decals = listOf(
            BloodDecal(Vec3(11.0f, 0.02f, 2.5f), 2.2f, 15f),
            BloodDecal(Vec3(2.2f, 0.02f, -5.5f), 1.6f, 70f),
            BloodDecal(Vec3(-9.5f, 0.02f, 1.0f), 1.4f, 140f),
            BloodDecal(Vec3(0.4f, 0.02f, -19.8f), 2.5f, 210f),
            BloodDecal(Vec3(-13.8f, 0.02f, 10.2f), 1.9f, 35f)
        )

        // Dynamic horror point lights (sickly fluorescent green, red emergency, amber beacon)
        val lights = listOf(
            PointLightData(Vec3(0f, 2.85f, 1.2f), 0.78f, 0.86f, 0.74f, 10.5f, flickers = true, requiresPower = false),
            PointLightData(Vec3(-10.5f, 2.85f, 1.0f), 0.62f, 0.74f, 0.68f, 10.0f, flickers = true, requiresPower = true),
            PointLightData(Vec3(11.0f, 2.85f, 1.2f), 0.85f, 0.92f, 0.86f, 11.0f, flickers = false, requiresPower = true),
            PointLightData(Vec3(-10.5f, 2.85f, -12.0f), 0.92f, 0.25f, 0.22f, 9.5f, flickers = false, requiresPower = false),
            PointLightData(Vec3(11.0f, 2.85f, -12.0f), 0.45f, 0.88f, 0.65f, 10.0f, flickers = true, requiresPower = true),
            PointLightData(Vec3(12.2f, 2.5f, -20.0f), 0.98f, 0.62f, 0.20f, 10.0f, flickers = true, requiresPower = false),
            PointLightData(Vec3(-14.2f, 2.9f, 13.5f), 0.90f, 0.30f, 0.26f, 13.0f, flickers = true, requiresPower = false),
            PointLightData(Vec3(14.0f, 2.6f, 13.2f), 0.98f, 0.78f, 0.28f, 14.0f, flickers = false, requiresPower = false)
        )

        // Patrol waypoints across the hospital
        val patrolWaypoints = listOf(
            Vec3(0f, 0f, -5.5f),
            Vec3(-10.5f, 0f, -5.5f),
            Vec3(-10.5f, 0f, -11.0f),
            Vec3(-18.5f, 0f, -12.0f),
            Vec3(0f, 0f, -13.0f),
            Vec3(0f, 0f, -20.0f),
            Vec3(10.0f, 0f, -20.0f),
            Vec3(10.5f, 0f, -11.0f),
            Vec3(10.5f, 0f, -5.5f),
            Vec3(10.5f, 0f, 1.5f),
            Vec3(0f, 0f, 1.0f),
            Vec3(-10.5f, 0f, 1.5f),
            Vec3(-10.5f, 0f, 11.0f)
        )

        return HospitalMap(
            rooms, walls, props, decals, lights, doors,
            hidingSpots, pickups, interactables, patrolWaypoints
        )
    }
}
