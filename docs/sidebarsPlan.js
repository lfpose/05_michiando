/**
 * Creating a sidebar enables you to:
 - create an ordered group of docs
 - render a sidebar for each doc of that group
 - provide next/previous navigation

 The sidebars can be generated from the filesystem, or explicitly defined here.

 Create as many sidebars as you want.
 */

// @ts-check

/** @type {import('@docusaurus/plugin-content-docs').SidebarsConfig} */
const sidebars = {
  planSidebar: [
    'plan_index',
    'TESTING_STRATEGY',
    {
      type: 'category',
      label: 'Implementation Steps',
      items: [
        'step_01_project_initialization',
        'step_02_navigation_structure',
        'step_03_design_system_constants',
        'step_04_essential_ui_components',
        'step_05_file_system_structure',
        'step_06_photo_storage_service',
        'step_07_metadata_management',
        'step_08_room_screen_shell',
        'step_09_camera_screen_shell',
        'step_10_detail_screen_foundation',
        'step_11_naming_modal_implementation',
        'step_12_camera_preview_controls',
        'step_13_photo_capture_preview',
        'step_14_image_processing_thumbnails',
        'step_15_save_flow_integration',
        'step_16_polaroid_component',
        'step_17_room_layout_algorithm',
        'step_18_photo_interactions_navigation',
        'step_19_end_to_end_integration',
        'step_20_performance_optimization_polish',
      ],
    },
    'REMAINING_STEPS_TEMPLATE',
  ],
};

export default sidebars;
