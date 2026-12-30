module.exports = {
  content: ["./app/src/main/assets/stitch/**/*.html"],
  theme: {
    extend: {
      colors: {
        primary:"#4EDEA3","on-primary":"#003824","primary-container":"#10B981","on-primary-container":"#002113",
        secondary:"#9ED2B5","on-secondary":"#013824","secondary-container":"#21523C","on-secondary-container":"#C8FDDE",
        tertiary:"#FFB3AF","on-tertiary":"#650911","tertiary-container":"#A43A3A","on-tertiary-container":"#FFDAD7",
        error:"#FFB4AB","on-error":"#690005","error-container":"#93000A","on-error-container":"#FFDAD6",
        background:"#0E1511","on-background":"#DDE4DD",surface:"#0E1511","surface-dim":"#09100C",
        "surface-bright":"#343B36","surface-container-lowest":"#09100C","surface-container-low":"#161D19",
        "surface-container":"#1A211D","surface-container-high":"#242C27","surface-container-highest":"#2F3632",
        "on-surface":"#DDE4DD","on-surface-variant":"#BBCABF",outline:"#86948A","outline-variant":"#3C4A42",
        "inverse-surface":"#DDE4DD","inverse-on-surface":"#2B322D","inverse-primary":"#006C49"
      },
      borderRadius:{xs:"4px",DEFAULT:"6px",md:"10px",lg:"14px",xl:"20px",full:"9999px"},
      spacing:{"gutter-2xs":"2px","gutter-xs":"4px","gutter-sm":"6px","gutter-md":"8px","gutter-lg":"12px","gutter-xl":"16px",section:"24px","page-margin":"12px"},
      fontFamily:{display:['"Red Hat Display"',"sans-serif"],headline:['"Red Hat Display"',"sans-serif"],title:["Commissioner","sans-serif"],body:["Commissioner","sans-serif"],label:["Commissioner","sans-serif"],mono:['"Spline Sans Mono"',"monospace"]},
      fontSize:{
        "display-lg":["36px",{lineHeight:"42px",letterSpacing:"-0.5px",fontWeight:"700"}],
        "display-lg-mobile":["28px",{lineHeight:"34px",letterSpacing:"-0.25px",fontWeight:"700"}],
        "headline-lg":["24px",{lineHeight:"30px",letterSpacing:"-0.25px",fontWeight:"600"}],
        "headline-sm":["18px",{lineHeight:"24px",fontWeight:"600"}],
        "title-md":["16px",{lineHeight:"22px",fontWeight:"600"}],
        "body-md":["14px",{lineHeight:"20px"}],"body-sm":["12px",{lineHeight:"16px",letterSpacing:"0.1px"}],
        "label-lg":["13px",{lineHeight:"18px",letterSpacing:"0.1px",fontWeight:"600"}],
        "label-sm":["12px",{lineHeight:"14px",letterSpacing:"0.2px",fontWeight:"500"}],
        "mono-lg":["18px",{lineHeight:"22px",fontWeight:"500"}],"mono-md":["14px",{lineHeight:"20px",fontWeight:"500"}],
        "mono-sm":["12px",{lineHeight:"14px",fontWeight:"500"}]
      },
      transitionDuration:{"key-press":"60ms","key-release":"120ms","panel-switch":"180ms"},
      transitionTimingFunction:{"key-press":"ease-out","key-release":"cubic-bezier(0.2, 0, 0, 1)","panel-switch":"cubic-bezier(0.2, 0, 0, 1)"}
    }
  },
  safelist: ["hidden","flex","block","grid"]
};